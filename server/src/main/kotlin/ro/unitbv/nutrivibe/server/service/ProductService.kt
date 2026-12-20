package ro.unitbv.nutrivibe.server.service

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ro.unitbv.nutrivibe.server.model.ProductDto
import ro.unitbv.nutrivibe.server.plugins.AppJson
import ro.unitbv.nutrivibe.server.plugins.NotFoundException
import ro.unitbv.nutrivibe.server.plugins.ValidationException
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

/**
 * Cauta un produs alimentar dupa codul de bare in baza publica OpenFoodFacts.
 * Serverul face cererea (Ktor Client), pastreaza doar valorile nutritionale
 * de care are nevoie aplicatia si le tine in cache, ca sa nu intrebe de doua ori.
 */
class ProductService(private val client: HttpClient) {

    private val cache = ConcurrentHashMap<String, ProductDto>()

    suspend fun findByBarcode(barcode: String): ProductDto {
        if (!barcode.matches(Regex("\\d{8,14}"))) {
            throw ValidationException("Codul de bare trebuie sa aiba intre 8 si 14 cifre")
        }
        cache[barcode]?.let { return it }

        val response = client.get("api/v2/product/$barcode.json") {
            parameter("fields", "product_name,brands,nutriments")
        }
        if (!response.status.isSuccess() && response.status.value != 404) {
            throw IllegalStateException("OpenFoodFacts a raspuns cu ${response.status}")
        }
        val body = response.body<OffResponse>()
        val product = body.product
        if (body.status != 1 || product == null || product.productName.isNullOrBlank()) {
            throw NotFoundException("Produsul nu a fost gasit")
        }

        val n = product.nutriments ?: OffNutriments()
        val result = ProductDto(
            barcode = barcode,
            name = listOfNotNull(product.productName, product.brands?.substringBefore(","))
                .joinToString(" - "),
            caloriesPer100g = (n.energyKcal ?: 0.0).roundToInt(),
            proteinPer100g = (n.proteins ?: 0.0).roundToInt(),
            carbsPer100g = (n.carbohydrates ?: 0.0).roundToInt(),
            fatsPer100g = (n.fat ?: 0.0).roundToInt(),
        )
        cache[barcode] = result
        return result
    }

    companion object {
        /** Clientul HTTP real folosit in productie (motorul CIO, cu timeout si JSON). */
        fun createClient(): HttpClient = HttpClient(io.ktor.client.engine.cio.CIO) {
            install(ContentNegotiation) { json(AppJson) }
            install(HttpTimeout) { requestTimeoutMillis = 10_000 }
            defaultRequest {
                url("https://world.openfoodfacts.org/")
                // OpenFoodFacts cere un User-Agent care identifica aplicatia
                headers.append(HttpHeaders.UserAgent, "NutriVibe-StudentProject/1.0")
            }
            expectSuccess = false
        }
    }
}

/** Doar campurile din raspunsul OpenFoodFacts de care avem nevoie. */
@Serializable
internal data class OffResponse(val status: Int = 0, val product: OffProduct? = null)

@Serializable
internal data class OffProduct(
    @SerialName("product_name") val productName: String? = null,
    val brands: String? = null,
    val nutriments: OffNutriments? = null,
)

@Serializable
internal data class OffNutriments(
    @SerialName("energy-kcal_100g") val energyKcal: Double? = null,
    @SerialName("proteins_100g") val proteins: Double? = null,
    @SerialName("carbohydrates_100g") val carbohydrates: Double? = null,
    @SerialName("fat_100g") val fat: Double? = null,
)
