package com.unitbv.fmi.fitnessapp.data.remote

import com.unitbv.fmi.fitnessapp.data.remote.dto.ErrorDto
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/** Eroare cu un mesaj pe care il putem arata direct utilizatorului (Snackbar, dialog). */
class ApiException(message: String, val statusCode: Int? = null, cause: Throwable? = null) : Exception(message, cause)

/**
 * Executa un apel de retea si transforma orice exceptie intr-un ApiException cu mesaj clar:
 * fara internet / server oprit, eroare HTTP de la server (cu mesajul trimis de server), etc.
 */
suspend fun <T> safeApiCall(block: suspend () -> T): T = try {
    block()
} catch (e: CancellationException) {
    throw e // anularea corutinei nu e o eroare, trebuie propagata
} catch (e: HttpException) {
    val serverMessage = e.response()?.errorBody()?.string()?.let { body ->
        runCatching { NetworkModule.json.decodeFromString<ErrorDto>(body).error }.getOrNull()
    }
    val message = serverMessage ?: when (e.code()) {
        401 -> "Sesiunea a expirat. Autentifica-te din nou."
        404 -> "Nu a fost gasit."
        else -> "Eroare de la server (${e.code()})."
    }
    throw ApiException(message, e.code(), e)
} catch (e: IOException) {
    throw ApiException("Nu ma pot conecta la server. Verifica internetul.", cause = e)
} catch (e: kotlinx.serialization.SerializationException) {
    throw ApiException("Raspuns invalid de la server.", cause = e)
}
