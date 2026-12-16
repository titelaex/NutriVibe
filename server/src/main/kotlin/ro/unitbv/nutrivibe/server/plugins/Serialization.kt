package ro.unitbv.nutrivibe.server.plugins

import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import kotlinx.serialization.json.Json

/** JSON-ul folosit de server: ignora campurile necunoscute, ca app-ul si serverul sa poata evolua separat. */
val AppJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    explicitNulls = false
}

/** ContentNegotiation transforma automat obiectele @Serializable in JSON si invers (call.receive / call.respond). */
fun Application.configureSerialization() {
    install(ContentNegotiation) {
        json(AppJson)
    }
}
