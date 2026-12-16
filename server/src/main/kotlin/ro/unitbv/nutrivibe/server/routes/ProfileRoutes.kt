package ro.unitbv.nutrivibe.server.routes

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import ro.unitbv.nutrivibe.server.model.ProfileDto
import ro.unitbv.nutrivibe.server.plugins.NotFoundException
import ro.unitbv.nutrivibe.server.plugins.currentUser
import ro.unitbv.nutrivibe.server.repository.ProfileRepository
import ro.unitbv.nutrivibe.server.service.NutritionCalculator
import ro.unitbv.nutrivibe.server.service.Validation

/**
 * GET /api/profile  -> profilul utilizatorului logat (404 daca nu a facut onboarding)
 * PUT /api/profile  -> salveaza profilul; serverul recalculeaza BMI/BMR/TDEE/macro-uri
 */
fun Route.profileRoutes(repository: ProfileRepository) {
    route("/profile") {
        get {
            val profile = repository.get(call.currentUser.uid)
                ?: throw NotFoundException("Profilul nu exista inca")
            call.respond(profile)
        }
        put {
            val request = call.receive<ProfileDto>()
            Validation.profile(request)
            val withResults = NutritionCalculator.calculate(request)
            call.respond(repository.save(call.currentUser.uid, withResults))
        }
    }
}
