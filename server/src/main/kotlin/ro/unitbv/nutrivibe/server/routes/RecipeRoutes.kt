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

/**
 * Retetele comunitatii: oricine logat le vede, doar autorul le poate modifica/sterge.
 * GET /api/recipes[?category=Prânz], GET /api/recipes/{id}, POST, PUT /{id}, DELETE /{id}
 */
fun Route.recipeRoutes(repository: RecipeRepository) {
    route("/recipes") {
        get {
            call.respond(repository.findAll(call.request.queryParameters["category"]))
        }
        get("/{id}") {
            val recipe = repository.findById(call.longParam("id")) ?: throw NotFoundException("Reteta nu exista")
            call.respond(recipe)
        }
        post {
            val recipe = call.receive<RecipeDto>()
            Validation.recipe(recipe)
            call.respond(HttpStatusCode.Created, repository.create(call.currentUser.uid, recipe))
        }
        put("/{id}") {
            val id = call.longParam("id")
            val recipe = call.receive<RecipeDto>()
            Validation.recipe(recipe)
            val existing = requireOwnRecipe(repository, id, call.currentUser.uid)
            repository.update(id, recipe)
            call.respond(recipe.copy(id = id, authorUid = existing.authorUid))
        }
        delete("/{id}") {
            val id = call.longParam("id")
            requireOwnRecipe(repository, id, call.currentUser.uid)
            repository.delete(id)
            call.respond(HttpStatusCode.NoContent)
        }
    }
}

private suspend fun requireOwnRecipe(repository: RecipeRepository, id: Long, uid: String): RecipeDto {
    val recipe = repository.findById(id) ?: throw NotFoundException("Reteta nu exista")
    if (recipe.authorUid != uid) throw ForbiddenException("Poti modifica doar retetele publicate de tine")
    return recipe
}
