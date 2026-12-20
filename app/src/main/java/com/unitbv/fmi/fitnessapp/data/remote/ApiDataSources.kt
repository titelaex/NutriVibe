package com.unitbv.fmi.fitnessapp.data.remote

import com.unitbv.fmi.fitnessapp.models.Meal
import com.unitbv.fmi.fitnessapp.models.Recipe
import com.unitbv.fmi.fitnessapp.models.UserStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.ZoneId

/*
 * Sursele remote ale aplicatiei, implementate cu Retrofit catre serverul nostru Ktor.
 * Utilizatorul e identificat pe server din token-ul Firebase (AuthInterceptor),
 * de aceea userId-ul primit de la repository nu mai e trimis in cerere.
 * Orice eroare devine ApiException (safeApiCall), cu mesaj potrivit pentru UI.
 */

class ApiProfileDataSource(private val api: NutriVibeApi) : ProfileRemoteDataSource {

    override suspend fun getProfile(userId: String): UserStats? = try {
        safeApiCall { api.getProfile() }.toModel()
    } catch (e: ApiException) {
        if (e.statusCode == 404) null else throw e // 404 = utilizatorul nu a facut onboarding
    }

    override suspend fun saveProfile(userId: String, profile: UserStats) {
        safeApiCall { api.saveProfile(profile.toDto()) }
    }
}

class ApiMealDataSource(
    private val api: NutriVibeApi,
    private val zoneId: () -> String = { ZoneId.systemDefault().id },
) : MealRemoteDataSource {

    override suspend fun getMeals(userId: String, date: String): List<Meal> =
        safeApiCall { api.getMeals(date, zoneId()) }.map { it.toModel(date) }

    override suspend fun saveMeal(userId: String, meal: Meal) {
        safeApiCall { api.saveMeal(meal.id, meal.toDto()) }
    }

    override suspend fun deleteMeal(userId: String, mealId: String) {
        safeApiCall { api.deleteMeal(mealId).requireSuccessOrNotFound() }
    }
}

class ApiRecipeDataSource(
    private val api: NutriVibeApi,
    private val currentUserId: () -> String?,
) : RecipeRemoteDataSource {

    override suspend fun getRecipes(): List<Pair<Recipe, String>> =
        safeApiCall { api.getRecipes() }.map { dto ->
            dto.toModel(currentUserId()) to dto.authorUid.orEmpty()
        }

    override suspend fun saveRecipe(authorId: String, recipe: Recipe) {
        safeApiCall { api.saveRecipe(recipe.id, recipe.toDto()) }
    }

    override suspend fun deleteRecipe(recipeId: String) {
        safeApiCall { api.deleteRecipe(recipeId).requireSuccessOrNotFound() }
    }
}

/** Exercitii (free-exercise-db) si citatul zilei (dummyjson), tot prin Retrofit. */
class ApiWorkoutDataSource(
    private val exerciseApi: ExerciseApi,
    private val quoteApi: QuoteApi,
) : WorkoutRemoteDataSource {

    override suspend fun getRandomWorkouts(count: Int) = safeApiCall {
        val exercises = exerciseApi.getExercises()
        // alegerea si transformarea a cateva sute de obiecte e munca de CPU -> Dispatchers.Default
        withContext(Dispatchers.Default) { exercises.shuffled().take(count).map { it.toWorkout() } }
    }

    override suspend fun getQuoteOfTheDay(): Quote {
        val dto = safeApiCall { quoteApi.getRandomQuote() }
        return Quote(
            text = dto.quote.ifBlank { DEFAULT_QUOTE.text },
            author = dto.author.ifBlank { DEFAULT_QUOTE.author },
        )
    }

    companion object {
        val DEFAULT_QUOTE = Quote("Nu te opri când ești obosit, oprește-te când ai terminat.", "NutriVibe")
    }
}

/** La stergere, 404 inseamna ca elementul nu exista oricum pe server (ex. nu fusese sincronizat). */
private fun retrofit2.Response<Unit>.requireSuccessOrNotFound() {
    if (!isSuccessful && code() != 404) throw retrofit2.HttpException(this)
}
