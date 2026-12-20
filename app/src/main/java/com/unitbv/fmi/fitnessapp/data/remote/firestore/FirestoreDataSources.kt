package com.unitbv.fmi.fitnessapp.data.remote.firestore

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.unitbv.fmi.fitnessapp.data.remote.MealRemoteDataSource
import com.unitbv.fmi.fitnessapp.data.remote.ProfileRemoteDataSource
import com.unitbv.fmi.fitnessapp.data.remote.RecipeRemoteDataSource
import com.unitbv.fmi.fitnessapp.models.Meal
import com.unitbv.fmi.fitnessapp.models.Recipe
import com.unitbv.fmi.fitnessapp.models.UserStats
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date

/*
 * Implementare TEMPORARA a surselor remote peste Firestore (cum functiona aplicatia initial).
 * Va fi inlocuita de clientul REST catre serverul Ktor. Timeout-ul evita ca un apel
 * sa astepte la nesfarsit cand telefonul e offline (Firestore altfel reincearca la infinit).
 */

private const val TIMEOUT_MS = 10_000L

class FirestoreProfileDataSource(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ProfileRemoteDataSource {

    override suspend fun getProfile(userId: String): UserStats? = withTimeout(TIMEOUT_MS) {
        val doc = db.collection("users").document(userId).get().await()
        if (doc.exists()) doc.toObject(UserStats::class.java) else null
    }

    override suspend fun saveProfile(userId: String, profile: UserStats) {
        withTimeout(TIMEOUT_MS) { db.collection("users").document(userId).set(profile).await() }
    }
}

/** DTO Firestore: are nevoie de var + valori implicite pentru deserializare. */
private data class FirestoreMeal(
    var id: String = "",
    var name: String = "",
    var grams: Int = 0,
    var calories: Int = 0,
    var protein: Int = 0,
    var carbs: Int = 0,
    var fats: Int = 0,
    var type: String = "",
    var timestamp: Timestamp = Timestamp.now()
)

class FirestoreMealDataSource(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : MealRemoteDataSource {

    private fun meals(userId: String) = db.collection("users").document(userId).collection("meals")

    override suspend fun getMeals(userId: String, date: String): List<Meal> = withTimeout(TIMEOUT_MS) {
        val day = LocalDate.parse(date)
        val zone = ZoneId.systemDefault()
        val start = Timestamp(Date.from(day.atStartOfDay(zone).toInstant()))
        val end = Timestamp(Date.from(day.plusDays(1).atStartOfDay(zone).toInstant()))
        meals(userId)
            .whereGreaterThanOrEqualTo("timestamp", start)
            .whereLessThan("timestamp", end)
            .get().await()
            .documents.mapNotNull { doc ->
                doc.toObject(FirestoreMeal::class.java)?.let { m ->
                    Meal(
                        id = m.id.ifBlank { doc.id }, name = m.name, grams = m.grams,
                        calories = m.calories, protein = m.protein, carbs = m.carbs, fats = m.fats,
                        type = m.type, date = date, timestamp = m.timestamp.toDate().time
                    )
                }
            }
    }

    override suspend fun saveMeal(userId: String, meal: Meal) {
        val dto = FirestoreMeal(
            id = meal.id, name = meal.name, grams = meal.grams, calories = meal.calories,
            protein = meal.protein, carbs = meal.carbs, fats = meal.fats, type = meal.type,
            timestamp = Timestamp(Date(meal.timestamp))
        )
        withTimeout(TIMEOUT_MS) { meals(userId).document(meal.id).set(dto).await() }
    }

    override suspend fun deleteMeal(userId: String, mealId: String) {
        withTimeout(TIMEOUT_MS) { meals(userId).document(mealId).delete().await() }
    }
}

private data class FirestoreRecipe(
    var id: String = "",
    var name: String = "",
    var calories: Int = 0,
    var protein: Int = 0,
    var carbs: Int = 0,
    var fats: Int = 0,
    var category: String = "",
    var ingredients: List<String> = emptyList(),
    var instructions: String = "",
    var difficulty: String = "Ușor",
    var prepTime: Int = 15,
    var authorId: String = ""
)

class FirestoreRecipeDataSource(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : RecipeRemoteDataSource {

    private val recipes get() = db.collection("community_recipes")

    override suspend fun getRecipes(): List<Pair<Recipe, String>> = withTimeout(TIMEOUT_MS) {
        recipes.get().await().documents.mapNotNull { doc ->
            doc.toObject(FirestoreRecipe::class.java)?.let { r ->
                Recipe(
                    id = r.id.ifBlank { doc.id }, name = r.name, calories = r.calories,
                    protein = r.protein, carbs = r.carbs, fats = r.fats, category = r.category,
                    ingredients = r.ingredients, instructions = r.instructions,
                    difficulty = r.difficulty, prepTime = r.prepTime
                ) to r.authorId
            }
        }
    }

    override suspend fun saveRecipe(authorId: String, recipe: Recipe) {
        val dto = FirestoreRecipe(
            id = recipe.id, name = recipe.name, calories = recipe.calories, protein = recipe.protein,
            carbs = recipe.carbs, fats = recipe.fats, category = recipe.category,
            ingredients = recipe.ingredients, instructions = recipe.instructions,
            difficulty = recipe.difficulty, prepTime = recipe.prepTime, authorId = authorId
        )
        withTimeout(TIMEOUT_MS) { recipes.document(recipe.id).set(dto).await() }
    }

    override suspend fun deleteRecipe(recipeId: String) {
        withTimeout(TIMEOUT_MS) { recipes.document(recipeId).delete().await() }
    }
}
