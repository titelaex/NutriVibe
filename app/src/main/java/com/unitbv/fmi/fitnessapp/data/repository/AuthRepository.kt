package com.unitbv.fmi.fitnessapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.FirebaseNetworkException
import kotlinx.coroutines.tasks.await

/**
 * Tot codul Firebase Auth sta aici; ecranele si ViewModel-urile nu mai ating FirebaseAuth.
 * (Interfata permite si inlocuirea cu un fake in teste.)
 */
interface AuthRepository {
    val currentUserId: String?
    val currentEmail: String?
    suspend fun signIn(email: String, password: String): Result<Unit>
    suspend fun register(email: String, password: String): Result<Unit>
    suspend fun sendPasswordReset(email: String): Result<Unit>
    /** Token-ul trimis serverului Ktor in header-ul Authorization. */
    suspend fun getIdToken(): String?
    fun signOut()
}

class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : AuthRepository {

    override val currentUserId: String? get() = auth.currentUser?.uid
    override val currentEmail: String? get() = auth.currentUser?.email

    override suspend fun signIn(email: String, password: String) = safeCall {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
        Unit
    }.mapError()

    override suspend fun register(email: String, password: String) = safeCall {
        auth.createUserWithEmailAndPassword(email.trim(), password).await()
        Unit
    }.mapError()

    override suspend fun sendPasswordReset(email: String) = safeCall {
        auth.sendPasswordResetEmail(email.trim()).await()
        Unit
    }.mapError()

    override suspend fun getIdToken(): String? =
        auth.currentUser?.getIdToken(false)?.await()?.token

    override fun signOut() = auth.signOut()

    /** Traduce exceptiile Firebase in mesaje pe care utilizatorul le intelege. */
    private fun Result<Unit>.mapError(): Result<Unit> = recoverCatching { e ->
        val message = when (e) {
            is FirebaseNetworkException -> "Nu există conexiune la internet."
            is FirebaseAuthWeakPasswordException -> "Parola este prea slabă (minim 6 caractere)."
            is FirebaseAuthUserCollisionException -> "Există deja un cont cu acest email."
            is FirebaseAuthInvalidUserException -> "Nu există niciun cont cu acest email."
            is FirebaseAuthInvalidCredentialsException -> "Email sau parolă incorecte."
            else -> e.localizedMessage ?: "A apărut o eroare de autentificare."
        }
        throw AuthException(message, e)
    }
}

class AuthException(message: String, cause: Throwable?) : Exception(message, cause)
