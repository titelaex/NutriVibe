package com.unitbv.fmi.fitnessapp.data.repository

import kotlin.coroutines.cancellation.CancellationException

/**
 * Ca runCatching, dar nu "inghite" CancellationException: daca ViewModel-ul e distrus
 * si corutina e anulata, anularea trebuie sa se propage, nu sa fie tratata ca eroare.
 */
inline fun <T> safeCall(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

/** Rezultatul unei scrieri offline-first: datele sunt mereu salvate in Room, serverul poate esua. */
enum class SyncStatus {
    /** salvat local si pe server */
    SYNCED,
    /** salvat doar local (ex. mod avion); va fi trimis la urmatorul refresh */
    LOCAL_ONLY
}

class NotAuthenticatedException : IllegalStateException("Utilizator neautentificat")
