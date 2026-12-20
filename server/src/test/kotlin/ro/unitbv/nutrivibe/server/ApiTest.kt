package ro.unitbv.nutrivibe.server

import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.bearer
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import ro.unitbv.nutrivibe.server.db.DatabaseFactory
import ro.unitbv.nutrivibe.server.model.MealDto
import ro.unitbv.nutrivibe.server.model.ProfileDto
import ro.unitbv.nutrivibe.server.model.RecipeDto
import ro.unitbv.nutrivibe.server.plugins.AppJson
import ro.unitbv.nutrivibe.server.plugins.FirebaseUser
import ro.unitbv.nutrivibe.server.plugins.Repositories
import ro.unitbv.nutrivibe.server.plugins.configureRouting
import ro.unitbv.nutrivibe.server.plugins.configureSerialization
import ro.unitbv.nutrivibe.server.plugins.configureStatusPages
import ro.unitbv.nutrivibe.server.repository.MealRepository
import ro.unitbv.nutrivibe.server.repository.ProfileRepository
import ro.unitbv.nutrivibe.server.repository.RecipeRepository
import ro.unitbv.nutrivibe.server.routes.dayBounds
import ro.unitbv.nutrivibe.server.service.ProductService
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Testeaza rutele cu o baza H2 in memorie si o autentificare falsa:
 * token-ul "Bearer user-a" devine utilizatorul cu uid "user-a".
 */
class ApiTest {

    private fun ApplicationTestBuilder.testServer() {
        application {
            val db = DatabaseFactory.init("jdbc:h2:mem:${UUID.randomUUID()};DB_CLOSE_DELAY=-1")
            configureSerialization()
            configureStatusPages()
            install(Authentication) {
                bearer("test") { authenticate { FirebaseUser(it.token, null) } }
            }
            configureRouting(
                Repositories(ProfileRepository(db), MealRepository(db), RecipeRepository(db), ProductService(ProductService.createClient())),
                authName = "test",
            )
        }
    }

    private suspend inline fun <reified T> HttpResponse.body(): T = AppJson.decodeFromString(bodyAsText())

    @Test
    fun `profilul este salvat si macro-urile sunt calculate pe server`() = testApplication {
        testServer()
        assertEquals(HttpStatusCode.NotFound, client.get("/api/profile") { header(HttpHeaders.Authorization, "Bearer user-a") }.status)

        val response = client.put("/api/profile") {
            header(HttpHeaders.Authorization, "Bearer user-a")
            contentType(ContentType.Application.Json)
            setBody(AppJson.encodeToString(ProfileDto(firstName = "Ana", age = 22, gender = "Feminin", height = 165f, weight = 60f, activityLevel = "Moderat", goal = "Menținere", bodyType = "Mezomorf")))
        }
        assertEquals(HttpStatusCode.OK, response.status)
        val saved = response.body<ProfileDto>()
        assertEquals(1360, saved.bmr) // 10*60 + 6.25*165 - 5*22 - 161
        assertTrue(saved.dailyCalories > 2000)
    }

    @Test
    fun `profil invalid intoarce 400`() = testApplication {
        testServer()
        val response = client.put("/api/profile") {
            header(HttpHeaders.Authorization, "Bearer user-a")
            contentType(ContentType.Application.Json)
            setBody(AppJson.encodeToString(ProfileDto(firstName = "", age = 5)))
        }
        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun `CRUD mese si izolare intre utilizatori`() = testApplication {
        testServer()
        val (from, _) = dayBounds("2026-12-16", "Europe/Bucharest")
        val created = client.post("/api/meals") {
            header(HttpHeaders.Authorization, "Bearer user-a")
            contentType(ContentType.Application.Json)
            setBody(AppJson.encodeToString(MealDto(name = "Omleta", calories = 320, timestamp = from + 3_600_000)))
        }
        assertEquals(HttpStatusCode.Created, created.status)
        val id = created.body<MealDto>().id!!

        val list = client.get("/api/meals?date=2026-12-16") { header(HttpHeaders.Authorization, "Bearer user-a") }.body<List<MealDto>>()
        assertEquals(1, list.size)
        val otherDay = client.get("/api/meals?date=2026-12-17") { header(HttpHeaders.Authorization, "Bearer user-a") }.body<List<MealDto>>()
        assertEquals(0, otherDay.size)
        val otherUser = client.get("/api/meals?date=2026-12-16") { header(HttpHeaders.Authorization, "Bearer user-b") }.body<List<MealDto>>()
        assertEquals(0, otherUser.size)

        val updated = client.put("/api/meals/$id") {
            header(HttpHeaders.Authorization, "Bearer user-a")
            contentType(ContentType.Application.Json)
            setBody(AppJson.encodeToString(MealDto(name = "Omleta mare", calories = 450, timestamp = from + 3_600_000)))
        }
        assertEquals(HttpStatusCode.OK, updated.status)
        val stolen = client.put("/api/meals/$id") {
            header(HttpHeaders.Authorization, "Bearer user-b")
            contentType(ContentType.Application.Json)
            setBody(AppJson.encodeToString(MealDto(name = "Hack", calories = 1, timestamp = from + 3_600_000)))
        }
        assertEquals(HttpStatusCode.Forbidden, stolen.status)
        assertEquals(HttpStatusCode.NotFound, client.delete("/api/meals/$id") { header(HttpHeaders.Authorization, "Bearer user-b") }.status)
        assertEquals(HttpStatusCode.NoContent, client.delete("/api/meals/$id") { header(HttpHeaders.Authorization, "Bearer user-a") }.status)
    }

    @Test
    fun `PUT cu id generat de aplicatie creeaza masa o singura data (idempotent)`() = testApplication {
        testServer()
        val (from, _) = dayBounds("2026-12-16", "Europe/Bucharest")
        val clientId = UUID.randomUUID().toString()
        repeat(2) { // aplicatia poate retrimite aceeasi masa daca prima incercare a picat
            val response = client.put("/api/meals/$clientId") {
                header(HttpHeaders.Authorization, "Bearer user-a")
                contentType(ContentType.Application.Json)
                setBody(AppJson.encodeToString(MealDto(name = "Iaurt", calories = 120, timestamp = from + 1_000)))
            }
            assertEquals(HttpStatusCode.OK, response.status)
        }
        val list = client.get("/api/meals?date=2026-12-16") { header(HttpHeaders.Authorization, "Bearer user-a") }.body<List<MealDto>>()
        assertEquals(listOf(clientId), list.map { it.id })
    }

    @Test
    fun `doar autorul poate sterge o reteta`() = testApplication {
        testServer()
        val created = client.post("/api/recipes") {
            header(HttpHeaders.Authorization, "Bearer user-a")
            contentType(ContentType.Application.Json)
            setBody(AppJson.encodeToString(RecipeDto(name = "Salata", calories = 200, ingredients = listOf("rosii", "castraveti"))))
        }.body<RecipeDto>()
        assertEquals(listOf("rosii", "castraveti"), created.ingredients)

        val all = client.get("/api/recipes") { header(HttpHeaders.Authorization, "Bearer user-b") }.body<List<RecipeDto>>()
        assertEquals(1, all.size)
        assertEquals(HttpStatusCode.Forbidden, client.delete("/api/recipes/${created.id}") { header(HttpHeaders.Authorization, "Bearer user-b") }.status)
        assertEquals(HttpStatusCode.NoContent, client.delete("/api/recipes/${created.id}") { header(HttpHeaders.Authorization, "Bearer user-a") }.status)
    }
}
