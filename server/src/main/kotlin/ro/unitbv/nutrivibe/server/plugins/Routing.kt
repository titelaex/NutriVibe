package ro.unitbv.nutrivibe.server.plugins

import io.ktor.server.application.Application
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable
import ro.unitbv.nutrivibe.server.repository.MealRepository
import ro.unitbv.nutrivibe.server.repository.ProfileRepository
import ro.unitbv.nutrivibe.server.repository.RecipeRepository
import ro.unitbv.nutrivibe.server.service.ProductService
import ro.unitbv.nutrivibe.server.routes.mealRoutes
import ro.unitbv.nutrivibe.server.routes.productRoutes
import ro.unitbv.nutrivibe.server.routes.profileRoutes
import ro.unitbv.nutrivibe.server.routes.recipeRoutes

@Serializable
data class HealthResponse(val status: String, val service: String)

@Serializable
data class MeResponse(val uid: String, val email: String?)

/** Dependintele rutelor, create o singura data in Application.module(). */
class Repositories(
    val profiles: ProfileRepository,
    val meals: MealRepository,
    val recipes: RecipeRepository,
    val products: ProductService,
)

/**
 * Toate rutele serverului. /health e public; tot ce e sub /api cere token Firebase valid.
 */
fun Application.configureRouting(repositories: Repositories, authName: String = FIREBASE_AUTH) {
    routing {
        get("/health") {
            call.respond(HealthResponse(status = "ok", service = "nutrivibe-server"))
        }
        authenticate(authName) {
            route("/api") {
                apiRoutes(repositories)
            }
        }
    }
}

fun Route.apiRoutes(repositories: Repositories) {
    get("/me") {
        val user = call.currentUser
        call.respond(MeResponse(user.uid, user.email))
    }
    profileRoutes(repositories.profiles)
    mealRoutes(repositories.meals)
    recipeRoutes(repositories.recipes)
    productRoutes(repositories.products)
}
