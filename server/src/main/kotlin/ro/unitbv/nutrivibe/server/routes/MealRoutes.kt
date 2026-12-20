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
import ro.unitbv.nutrivibe.server.model.MealDto
import ro.unitbv.nutrivibe.server.plugins.ForbiddenException
import ro.unitbv.nutrivibe.server.plugins.NotFoundException
import ro.unitbv.nutrivibe.server.plugins.ValidationException
import ro.unitbv.nutrivibe.server.plugins.currentUser
import ro.unitbv.nutrivibe.server.repository.MealRepository
import ro.unitbv.nutrivibe.server.service.Validation
import java.time.DateTimeException
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeParseException
import java.util.UUID

/**
 * GET    /api/meals?date=2026-12-16&tz=Europe/Bucharest -> mesele din ziua respectiva
 * POST   /api/meals          -> adauga o masa, serverul genereaza id-ul (201 + masa cu id)
 * PUT    /api/meals/{id}     -> creeaza sau inlocuieste masa cu id-ul dat (idempotent;
 *                               aplicatia il foloseste la sincronizarea offline-first)
 * DELETE /api/meals/{id}     -> sterge o masa (204)
 */
fun Route.mealRoutes(repository: MealRepository) {
    route("/meals") {
        get {
            val date = call.request.queryParameters["date"]
                ?: throw ValidationException("Parametrul 'date' (YYYY-MM-DD) este obligatoriu")
            val zone = call.request.queryParameters["tz"] ?: "Europe/Bucharest"
            val (from, to) = dayBounds(date, zone)
            call.respond(repository.findBetween(call.currentUser.uid, from, to))
        }
        post {
            val meal = call.receive<MealDto>()
            Validation.meal(meal)
            val id = UUID.randomUUID().toString()
            call.respond(HttpStatusCode.Created, repository.save(call.currentUser.uid, id, meal))
        }
        put("/{id}") {
            val id = call.idParam()
            val meal = call.receive<MealDto>()
            Validation.meal(meal)
            val uid = call.currentUser.uid
            val owner = repository.ownerOf(id)
            if (owner != null && owner != uid) throw ForbiddenException("Masa apartine altui utilizator")
            call.respond(repository.save(uid, id, meal))
        }
        delete("/{id}") {
            val id = call.idParam()
            if (!repository.delete(call.currentUser.uid, id)) throw NotFoundException("Masa nu exista")
            call.respond(HttpStatusCode.NoContent)
        }
    }
}

/** Inceputul si sfarsitul zilei (in milisecunde) in fusul orar al utilizatorului. */
internal fun dayBounds(date: String, zoneId: String): Pair<Long, Long> = try {
    val zone = ZoneId.of(zoneId)
    val day = LocalDate.parse(date)
    day.atStartOfDay(zone).toInstant().toEpochMilli() to
        day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
} catch (e: DateTimeParseException) {
    throw ValidationException("Data trebuie sa fie in formatul YYYY-MM-DD")
} catch (e: DateTimeException) {
    throw ValidationException("Fus orar invalid")
}
