package ro.unitbv.nutrivibe.server.routes

import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import ro.unitbv.nutrivibe.server.model.RecipeDto
import ro.unitbv.nutrivibe.server.plugins.ForbiddenException
import ro.unitbv.nutrivibe.server.plugins.NotFoundException
import ro.unitbv.nutrivibe.server.plugins.currentUser
import ro.unitbv.nutrivibe.server.repository.RecipeRepository
import ro.unitbv.nutrivibe.server.service.Validation
import java.util.UUID

/**
 * Retetele comunitatii: oricine logat le vede, doar autorul le poate modifica/sterge.
 * GET /api/recipes[?category=Prânz], GET /api/recipes/{id}, POST, DELETE /{id}
 * PUT /api/recipes/{id} -> creeaza reteta cu id-ul dat de aplicatie sau o modifica (doar autorul)
 */
fun Route.recipeRoutes(repository: RecipeRepository) {
    route("/recipes") {
        get {
            call.respond(repository.findAll(call.request.queryParameters["category"]))
        }
        get("/{id}") {
            val recipe = repository.findById(call.idParam()) ?: throw NotFoundException("Reteta nu exista")
            call.respond(recipe)
        }
        post {
            val recipe = call.receive<RecipeDto>()
            Validation.recipe(recipe)
            val id = UUID.randomUUID().toString()
            call.respond(HttpStatusCode.Created, repository.save(call.currentUser.uid, id, recipe))
        }
        put("/{id}") {
            val id = call.idParam()
            val recipe = call.receive<RecipeDto>()
            Validation.recipe(recipe)
            val uid = call.currentUser.uid
            val existing = repository.findById(id)
            if (existing != null && existing.authorUid != uid) {
                throw ForbiddenException("Poti modifica doar retetele publicate de tine")
            }
            call.respond(repository.save(uid, id, recipe))
        }
        delete("/{id}") {
            val id = call.idParam()
            requireOwnRecipe(repository, id, call.currentUser.uid)
            repository.delete(id)
            call.respond(HttpStatusCode.NoContent)
        }
    }
}

private suspend fun requireOwnRecipe(repository: RecipeRepository, id: String, uid: String): RecipeDto {
    val recipe = repository.findById(id) ?: throw NotFoundException("Reteta nu exista")
    if (recipe.authorUid != uid) throw ForbiddenException("Poti modifica doar retetele publicate de tine")
    return recipe
}
