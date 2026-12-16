package ro.unitbv.nutrivibe.server.plugins

import io.ktor.server.application.Application
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(val status: String, val service: String)

@Serializable
data class MeResponse(val uid: String, val email: String?)

/**
 * Toate rutele serverului. /health e public; tot ce e sub /api cere token Firebase valid.
 */
fun Application.configureRouting() {
    routing {
        get("/health") {
            call.respond(HealthResponse(status = "ok", service = "nutrivibe-server"))
        }
        authenticate(FIREBASE_AUTH) {
            route("/api") {
                get("/me") {
                    val user = call.currentUser
                    call.respond(MeResponse(user.uid, user.email))
                }
            }
        }
    }
}
