package ro.unitbv.nutrivibe.server.repository

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.statements.UpdateBuilder
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import ro.unitbv.nutrivibe.server.db.RecipesTable
import ro.unitbv.nutrivibe.server.db.dbQuery
import ro.unitbv.nutrivibe.server.model.RecipeDto

class RecipeRepository(private val db: Database) {

    suspend fun findAll(category: String?): List<RecipeDto> = dbQuery(db) {
        val query = RecipesTable.selectAll()
        if (!category.isNullOrBlank()) query.where { RecipesTable.category eq category }
        query.orderBy(RecipesTable.name).map { it.toRecipe() }
    }

    suspend fun findById(id: String): RecipeDto? = dbQuery(db) {
        RecipesTable.selectAll().where { RecipesTable.id eq id }.singleOrNull()?.toRecipe()
    }

    /** Creeaza sau inlocuieste reteta (upsert). Autorul se stabileste la creare si nu se mai schimba. */
    suspend fun save(authorUid: String, id: String, r: RecipeDto): RecipeDto = dbQuery(db) {
        val updated = RecipesTable.update({ RecipesTable.id eq id }) { it.fill(r) }
        if (updated == 0) {
            RecipesTable.insert {
                it[RecipesTable.id] = id
                it[RecipesTable.authorUid] = authorUid
                it.fill(r)
            }
        }
        r.copy(id = id, authorUid = authorUid)
    }

    suspend fun delete(id: String): Unit = dbQuery(db) {
        RecipesTable.deleteWhere { RecipesTable.id eq id }
    }

    private fun UpdateBuilder<*>.fill(r: RecipeDto) {
        this[RecipesTable.name] = r.name.trim()
        this[RecipesTable.calories] = r.calories
        this[RecipesTable.protein] = r.protein
        this[RecipesTable.carbs] = r.carbs
        this[RecipesTable.fats] = r.fats
        this[RecipesTable.category] = r.category
        this[RecipesTable.ingredients] = r.ingredients.joinToString("\n")
        this[RecipesTable.instructions] = r.instructions
        this[RecipesTable.difficulty] = r.difficulty
        this[RecipesTable.prepTime] = r.prepTime
    }

    private fun ResultRow.toRecipe() = RecipeDto(
        id = this[RecipesTable.id],
        authorUid = this[RecipesTable.authorUid],
        name = this[RecipesTable.name],
        calories = this[RecipesTable.calories],
        protein = this[RecipesTable.protein],
        carbs = this[RecipesTable.carbs],
        fats = this[RecipesTable.fats],
        category = this[RecipesTable.category],
        ingredients = this[RecipesTable.ingredients].lines().filter { it.isNotBlank() },
        instructions = this[RecipesTable.instructions],
        difficulty = this[RecipesTable.difficulty],
        prepTime = this[RecipesTable.prepTime],
    )
}
