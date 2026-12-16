package ro.unitbv.nutrivibe.server.plugins

import io.ktor.server.application.Application
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(val status: String, val service: String)

/** Toate rutele serverului. /health e public si arata ca serverul ruleaza. */
fun Application.configureRouting() {
    routing {
        get("/health") {
            call.respond(HealthResponse(status = "ok", service = "nutrivibe-server"))
        }
    }
}
