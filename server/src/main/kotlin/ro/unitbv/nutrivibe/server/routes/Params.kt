package ro.unitbv.nutrivibe.server.routes

import io.ktor.server.application.ApplicationCall
import ro.unitbv.nutrivibe.server.plugins.ValidationException

/** Citeste un id de tip text (UUID) din ruta, ex. {id}; arunca 400 daca e gol sau prea lung. */
fun ApplicationCall.idParam(name: String = "id"): String =
    parameters[name]?.takeIf { it.isNotBlank() && it.length <= 64 }
        ?: throw ValidationException("Parametrul '$name' este invalid")
