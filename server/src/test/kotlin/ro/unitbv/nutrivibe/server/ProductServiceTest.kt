package ro.unitbv.nutrivibe.server

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import ro.unitbv.nutrivibe.server.plugins.AppJson
import ro.unitbv.nutrivibe.server.plugins.NotFoundException
import ro.unitbv.nutrivibe.server.plugins.ValidationException
import ro.unitbv.nutrivibe.server.service.ProductService
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** Testeaza ProductService cu un server OpenFoodFacts simulat (MockEngine), fara internet. */
class ProductServiceTest {

    private var calls = 0

    private fun service(responseJson: String) = ProductService(HttpClient(MockEngine) {
        engine {
            addHandler {
                calls++
                respond(responseJson, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
            }
        }
        install(ContentNegotiation) { json(AppJson) }
    })

    @Test
    fun `produs gasit si pus in cache`() = runTest {
        val s = service("""{"status":1,"product":{"product_name":"Iaurt grecesc","brands":"Olympus,Other","nutriments":{"energy-kcal_100g":97.4,"proteins_100g":9,"carbohydrates_100g":3.9,"fat_100g":5}}}""")
        val p = s.findByBarcode("5201054017524")
        assertEquals("Iaurt grecesc - Olympus", p.name)
        assertEquals(97, p.caloriesPer100g)
        assertEquals(9, p.proteinPer100g)
        s.findByBarcode("5201054017524")
        assertEquals(1, calls)
    }

    @Test
    fun `produs inexistent si cod invalid`() = runTest {
        val s = service("""{"status":0}""")
        assertFailsWith<NotFoundException> { s.findByBarcode("12345678") }
        assertFailsWith<ValidationException> { s.findByBarcode("abc") }
    }
}
