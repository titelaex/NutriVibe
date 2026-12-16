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

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(FirebaseAuth.getInstance()))
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
            })
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    val api: NutriVibeApi by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(NutriVibeApi::class.java)
    }
}
