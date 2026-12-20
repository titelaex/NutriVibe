package ro.unitbv.nutrivibe.server.routes

import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import ro.unitbv.nutrivibe.server.plugins.ValidationException
import ro.unitbv.nutrivibe.server.service.ProductService

/** GET /api/products/{barcode} -> valorile nutritionale ale produsului scanat in aplicatie. */
fun Route.productRoutes(productService: ProductService) {
    get("/products/{barcode}") {
        val barcode = call.parameters["barcode"] ?: throw ValidationException("Lipseste codul de bare")
        call.respond(productService.findByBarcode(barcode))
    }
}
