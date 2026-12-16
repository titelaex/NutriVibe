package ro.unitbv.nutrivibe.server.plugins

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import kotlinx.serialization.Serializable

/** Corpul JSON trimis la orice eroare, ca aplicatia mobila sa poata afisa un mesaj clar. */
@Serializable
data class ErrorResponse(val error: String)

/** Erori de business aruncate din rute/servicii si traduse in coduri HTTP. */
class ValidationException(message: String) : RuntimeException(message)
class NotFoundException(message: String) : RuntimeException(message)
class ForbiddenException(message: String) : RuntimeException(message)

/**
 * StatusPages prinde exceptiile aruncate in rute si le transforma intr-un raspuns
 * HTTP corect (400/403/404/500), in loc ca serverul sa intoarca o pagina de eroare goala.
 */
fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<ValidationException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse(cause.message ?: "Date invalide"))
        }
        exception<BadRequestException> { call, _ ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse("Corpul cererii nu este un JSON valid"))
        }
        exception<NotFoundException> { call, cause ->
            call.respond(HttpStatusCode.NotFound, ErrorResponse(cause.message ?: "Nu a fost gasit"))
        }
        exception<ForbiddenException> { call, cause ->
            call.respond(HttpStatusCode.Forbidden, ErrorResponse(cause.message ?: "Acces interzis"))
        }
        exception<Throwable> { call, cause ->
            call.application.environment.log.error("Eroare neasteptata", cause)
            call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Eroare interna de server"))
        }
    }
}
