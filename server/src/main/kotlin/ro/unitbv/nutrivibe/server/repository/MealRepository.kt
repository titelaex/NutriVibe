package ro.unitbv.nutrivibe.server.repository

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.greaterEq
import org.jetbrains.exposed.v1.core.less
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import ro.unitbv.nutrivibe.server.db.MealsTable
import ro.unitbv.nutrivibe.server.db.dbQuery
import ro.unitbv.nutrivibe.server.model.MealDto

/** Toate operatiile filtreaza dupa uid: un utilizator nu poate vedea/modifica mesele altuia. */
class MealRepository(private val db: Database) {

    /** Mesele din intervalul [fromMillis, toMillis). */
    suspend fun findBetween(uid: String, fromMillis: Long, toMillis: Long): List<MealDto> = dbQuery(db) {
        MealsTable.selectAll()
            .where { (MealsTable.uid eq uid) and (MealsTable.timestamp greaterEq fromMillis) and (MealsTable.timestamp less toMillis) }
            .orderBy(MealsTable.timestamp)
            .map { it.toMeal() }
    }

    suspend fun create(uid: String, meal: MealDto): MealDto = dbQuery(db) {
        val id = MealsTable.insertAndGetId {
            it[MealsTable.uid] = uid
            it[name] = meal.name.trim()
            it[grams] = meal.grams
            it[calories] = meal.calories
            it[protein] = meal.protein
            it[carbs] = meal.carbs
            it[fats] = meal.fats
            it[type] = meal.type
            it[timestamp] = meal.timestamp
        }
        meal.copy(id = id.value)
    }

    /** @return true daca masa exista si apartine utilizatorului. */
    suspend fun update(uid: String, id: Long, meal: MealDto): Boolean = dbQuery(db) {
        MealsTable.update({ (MealsTable.id eq id) and (MealsTable.uid eq uid) }) {
            it[name] = meal.name.trim()
            it[grams] = meal.grams
            it[calories] = meal.calories
            it[protein] = meal.protein
            it[carbs] = meal.carbs
            it[fats] = meal.fats
            it[type] = meal.type
            it[timestamp] = meal.timestamp
        } > 0
    }

    suspend fun delete(uid: String, id: Long): Boolean = dbQuery(db) {
        MealsTable.deleteWhere { (MealsTable.id eq id) and (MealsTable.uid eq uid) } > 0
    }

    private fun ResultRow.toMeal() = MealDto(
        id = this[MealsTable.id].value,
        name = this[MealsTable.name],
        grams = this[MealsTable.grams],
        calories = this[MealsTable.calories],
        protein = this[MealsTable.protein],
        carbs = this[MealsTable.carbs],
        fats = this[MealsTable.fats],
        type = this[MealsTable.type],
        timestamp = this[MealsTable.timestamp],
    )
}
