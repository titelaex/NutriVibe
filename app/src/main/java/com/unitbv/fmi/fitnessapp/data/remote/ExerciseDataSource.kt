package com.unitbv.fmi.fitnessapp.data.remote

import com.unitbv.fmi.fitnessapp.data.HttpHelper
import com.unitbv.fmi.fitnessapp.models.Workout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.Locale

/**
 * Sursa de exercitii (free-exercise-db pe GitHub) + citatul zilei (dummyjson).
 * Logica de parsare a fost mutata aici din WorkoutsScreen. Va fi inlocuita de Retrofit.
 */
class HttpWorkoutDataSource : WorkoutRemoteDataSource {

    override suspend fun getRandomWorkouts(count: Int): List<Workout> {
        val body = HttpHelper.fetchUrl(EXERCISES_URL)
            ?: throw IOException("Nu s-au putut descarca exercitiile")
        // parsarea unui JSON mare e munca de CPU -> Dispatchers.Default, nu main thread
        return withContext(Dispatchers.Default) {
            val array = JSONArray(body)
            (0 until array.length()).shuffled().take(count).map { index ->
                parseWorkout(array.getJSONObject(index))
            }
        }
    }

    override suspend fun getQuoteOfTheDay(): Quote {
        val body = HttpHelper.fetchUrl(QUOTE_URL) ?: throw IOException("Citatul nu e disponibil")
        val json = JSONObject(body)
        return Quote(
            text = json.optString("quote", DEFAULT_QUOTE.text),
            author = json.optString("author", DEFAULT_QUOTE.author)
        )
    }

    private fun parseWorkout(item: JSONObject): Workout {
        val category = item.optString("category", "strength")
        val level = item.optString("level", "beginner")
        val firstInstruction = item.optJSONArray("instructions")?.optString(0).orEmpty()
            .ifBlank { "Nu exista descriere." }
        val isTimed = listOf("stretch", "yoga", "cardio").any { category.lowercase().contains(it) }
        val reps = if (isTimed) listOf("30s", "45s", "60s").random() else "${listOf(8, 10, 12, 15).random()} reps"
        val difficulty = when (level.lowercase()) {
            "beginner" -> "Beginner"
            "expert" -> "Expert"
            else -> "Intermediate"
        }
        return Workout(
            id = item.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
            name = item.optString("name", "Exercise"),
            description = "${(3..5).random()} sets x $reps | ${firstInstruction.take(100)}",
            category = category.replaceFirstChar { it.titlecase(Locale.ROOT) },
            durationMin = when (difficulty) { "Beginner" -> 10; "Intermediate" -> 15; else -> 20 },
            difficulty = difficulty
        )
    }

    companion object {
        private const val EXERCISES_URL =
            "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/dist/exercises.json"
        private const val QUOTE_URL = "https://dummyjson.com/quotes/random"
        val DEFAULT_QUOTE = Quote("Nu te opri când ești obosit, oprește-te când ai terminat.", "NutriVibe")
    }
}
