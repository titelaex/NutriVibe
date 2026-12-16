package com.unitbv.fmi.fitnessapp.data.remote

import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import okhttp3.Interceptor
import okhttp3.Response
import java.util.concurrent.TimeUnit

/**
 * Adauga header-ul "Authorization: Bearer <ID token Firebase>" la fiecare cerere.
 * Interceptor-ii OkHttp ruleaza pe un thread de fundal, deci aici putem astepta
 * blocant (Tasks.await) token-ul; Firebase il reimprospateaza singur cand expira.
 */
class AuthInterceptor(private val auth: FirebaseAuth) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val user = auth.currentUser
        val token = user?.let {
            runCatching { Tasks.await(it.getIdToken(false), 10, TimeUnit.SECONDS).token }.getOrNull()
        }
        val request = if (token != null) {
            chain.request().newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            chain.request()
        }
        return chain.proceed(request)
    }
}
