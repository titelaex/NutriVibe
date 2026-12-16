package ro.unitbv.nutrivibe.server

import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.config.ApplicationConfig
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Porneste serverul de test cu application.yaml (care incarca si modulul). */
fun ApplicationTestBuilder.setup() {
    environment { config = ApplicationConfig("application.yaml") }
}

class HealthTest {
    @Test
    fun `health raspunde ok`() = testApplication {
        setup()
        val response = client.get("/health")
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("\"ok\""))
    }

    @Test
    fun `rutele api cer token`() = testApplication {
        setup()
        assertEquals(HttpStatusCode.Unauthorized, client.get("/api/me").status)
        val invalid = client.get("/api/me") { header(HttpHeaders.Authorization, "Bearer nu-e-un-jwt") }
        assertEquals(HttpStatusCode.Unauthorized, invalid.status)
    }
}
