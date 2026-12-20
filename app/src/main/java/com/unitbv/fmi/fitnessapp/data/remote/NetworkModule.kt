package com.unitbv.fmi.fitnessapp.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.unitbv.fmi.fitnessapp.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Construieste o singura data clientul HTTP (OkHttp) si Retrofit.
 * BASE_URL vine din BuildConfig (setat din local.properties), nu e scris in cod.
 */
object NetworkModule {

    /** Ignoram campurile in plus, ca app-ul sa nu crape daca serverul adauga ceva nou. */
    val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    private val converter by lazy { json.asConverterFactory("application/json".toMediaType()) }

    /** Client fara token, pentru API-urile publice (exercitii, citate). */
    private val publicClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
            })
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    /** Client pentru serverul nostru: acelasi client, plus token-ul Firebase pe fiecare cerere. */
    private val okHttpClient: OkHttpClient by lazy {
        publicClient.newBuilder()
            .addInterceptor(AuthInterceptor(FirebaseAuth.getInstance()))
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private fun retrofit(baseUrl: String, client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(converter)
            .build()

    val api: NutriVibeApi by lazy {
        retrofit(BuildConfig.BASE_URL, okHttpClient).create(NutriVibeApi::class.java)
    }

    val exerciseApi: ExerciseApi by lazy {
        retrofit("https://raw.githubusercontent.com/", publicClient).create(ExerciseApi::class.java)
    }

    val quoteApi: QuoteApi by lazy {
        retrofit("https://dummyjson.com/", publicClient).create(QuoteApi::class.java)
    }
}
