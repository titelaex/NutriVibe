package ro.unitbv.nutrivibe.server.routes

import io.ktor.server.application.ApplicationCall
import ro.unitbv.nutrivibe.server.plugins.ValidationException

/** Citeste un parametru de ruta numeric, ex. {id}; arunca 400 daca nu e numar. */
fun ApplicationCall.longParam(name: String): Long =
    parameters[name]?.toLongOrNull() ?: throw ValidationException("Parametrul '$name' trebuie sa fie numeric")
