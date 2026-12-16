package ro.unitbv.nutrivibe.server.repository

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import ro.unitbv.nutrivibe.server.db.RecipesTable
import ro.unitbv.nutrivibe.server.db.dbQuery
import ro.unitbv.nutrivibe.server.model.RecipeDto

class RecipeRepository(private val db: Database) {

    suspend fun findAll(category: String?): List<RecipeDto> = dbQuery(db) {
        val query = RecipesTable.selectAll()
        if (!category.isNullOrBlank()) query.where { RecipesTable.category eq category }
        query.orderBy(RecipesTable.id).map { it.toRecipe() }
    }

    suspend fun findById(id: Long): RecipeDto? = dbQuery(db) {
        RecipesTable.selectAll().where { RecipesTable.id eq id }.singleOrNull()?.toRecipe()
    }

    suspend fun create(authorUid: String, r: RecipeDto): RecipeDto = dbQuery(db) {
        val id = RecipesTable.insertAndGetId {
            it[RecipesTable.authorUid] = authorUid
            it[name] = r.name.trim()
            it[calories] = r.calories
            it[protein] = r.protein
            it[carbs] = r.carbs
            it[fats] = r.fats
            it[category] = r.category
            it[ingredients] = r.ingredients.joinToString("\n")
            it[instructions] = r.instructions
            it[difficulty] = r.difficulty
            it[prepTime] = r.prepTime
        }
        r.copy(id = id.value, authorUid = authorUid)
    }

    suspend fun update(id: Long, r: RecipeDto): Unit = dbQuery(db) {
        RecipesTable.update({ RecipesTable.id eq id }) {
            it[name] = r.name.trim()
            it[calories] = r.calories
            it[protein] = r.protein
            it[carbs] = r.carbs
            it[fats] = r.fats
            it[category] = r.category
            it[ingredients] = r.ingredients.joinToString("\n")
            it[instructions] = r.instructions
            it[difficulty] = r.difficulty
            it[prepTime] = r.prepTime
        }
    }

    suspend fun delete(id: Long): Unit = dbQuery(db) {
        RecipesTable.deleteWhere { RecipesTable.id eq id }
    }

    private fun ResultRow.toRecipe() = RecipeDto(
        id = this[RecipesTable.id].value,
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
