package ro.unitbv.nutrivibe.server.model

import kotlinx.serialization.Serializable

/**
 * Obiectele JSON schimbate cu aplicatia mobila (contractul API).
 * Aplicatia are aceleasi clase in pachetul data.remote.dto.
 */

@Serializable
data class ProfileDto(
    val firstName: String = "",
    val lastName: String = "",
    val age: Int = 0,
    val gender: String = "",
    val height: Float = 0f,
    val weight: Float = 0f,
    val activityLevel: String = "",
    val workoutsPerWeek: Int = 0,
    val goal: String = "",
    val goalRhythm: Float = 0f,
    val bodyType: String = "",
    val dietaryRestrictions: String = "",
    val allergies: String = "",
    val medicalConditions: String = "",
    // calculate de server
    val bmi: Float = 0f,
    val bmr: Int = 0,
    val tdee: Int = 0,
    val dailyCalories: Int = 0,
    val proteinGrams: Int = 0,
    val carbGrams: Int = 0,
    val fatGrams: Int = 0,
    val fiberGrams: Int = 0,
    val calorieStreak: Int = 0,
    val lastStreakDate: String = "",
)

/** id: UUID generat de aplicatie; daca lipseste (POST), il genereaza serverul. */
@Serializable
data class MealDto(
    val id: String? = null,
    val name: String,
    val grams: Int = 0,
    val calories: Int,
    val protein: Int = 0,
    val carbs: Int = 0,
    val fats: Int = 0,
    val type: String = "Prânz",
    val timestamp: Long,
)

@Serializable
data class RecipeDto(
    val id: String? = null,
    val authorUid: String? = null,
    val name: String,
    val calories: Int,
    val protein: Int = 0,
    val carbs: Int = 0,
    val fats: Int = 0,
    val category: String = "Prânz",
    val ingredients: List<String> = emptyList(),
    val instructions: String = "",
    val difficulty: String = "Ușor",
    val prepTime: Int = 15,
)

/** Produs gasit dupa codul de bare (valori la 100 g). */
@Serializable
data class ProductDto(
    val barcode: String,
    val name: String,
    val caloriesPer100g: Int,
    val proteinPer100g: Int,
    val carbsPer100g: Int,
    val fatsPer100g: Int,
)
