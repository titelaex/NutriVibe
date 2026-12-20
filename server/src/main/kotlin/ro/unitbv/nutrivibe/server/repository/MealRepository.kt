package ro.unitbv.nutrivibe.server.repository

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.greaterEq
import org.jetbrains.exposed.v1.core.less
import org.jetbrains.exposed.v1.core.statements.UpdateBuilder
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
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

    /** uid-ul proprietarului mesei, sau null daca masa nu exista. */
    suspend fun ownerOf(id: String): String? = dbQuery(db) {
        MealsTable.selectAll().where { MealsTable.id eq id }.singleOrNull()?.get(MealsTable.uid)
    }

    /**
     * Creeaza masa daca nu exista, altfel o inlocuieste (upsert).
     * Apelantul verifica inainte ca masa nu apartine altui utilizator.
     */
    suspend fun save(uid: String, id: String, meal: MealDto): MealDto = dbQuery(db) {
        val updated = MealsTable.update({ (MealsTable.id eq id) and (MealsTable.uid eq uid) }) { it.fill(meal) }
        if (updated == 0) {
            MealsTable.insert {
                it[MealsTable.id] = id
                it[MealsTable.uid] = uid
                it.fill(meal)
            }
        }
        meal.copy(id = id)
    }

    suspend fun delete(uid: String, id: String): Boolean = dbQuery(db) {
        MealsTable.deleteWhere { (MealsTable.id eq id) and (MealsTable.uid eq uid) } > 0
    }

    private fun UpdateBuilder<*>.fill(meal: MealDto) {
        this[MealsTable.name] = meal.name.trim()
        this[MealsTable.grams] = meal.grams
        this[MealsTable.calories] = meal.calories
        this[MealsTable.protein] = meal.protein
        this[MealsTable.carbs] = meal.carbs
        this[MealsTable.fats] = meal.fats
        this[MealsTable.type] = meal.type
        this[MealsTable.timestamp] = meal.timestamp
    }

    private fun ResultRow.toMeal() = MealDto(
        id = this[MealsTable.id],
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
