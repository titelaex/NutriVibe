package com.unitbv.fmi.fitnessapp.data.remote

import com.unitbv.fmi.fitnessapp.data.remote.dto.ExerciseDto
import com.unitbv.fmi.fitnessapp.data.remote.dto.MealDto
import com.unitbv.fmi.fitnessapp.data.remote.dto.ProfileDto
import com.unitbv.fmi.fitnessapp.data.remote.dto.RecipeDto
import com.unitbv.fmi.fitnessapp.models.Meal
import com.unitbv.fmi.fitnessapp.models.Recipe
import com.unitbv.fmi.fitnessapp.models.UserStats
import com.unitbv.fmi.fitnessapp.models.Workout
import java.util.Locale
import java.util.UUID

/*
 * Conversii intre DTO-urile retelei si modelele aplicatiei. Sunt functii pure,
 * deci se pot testa usor cu JUnit (vezi ApiMappersTest).
 */

fun ProfileDto.toModel() = UserStats(
    firstName = firstName, lastName = lastName, age = age, gender = gender,
    height = height, weight = weight, activityLevel = activityLevel,
    workoutsPerWeek = workoutsPerWeek, goal = goal, goalRhythm = goalRhythm,
    bodyType = bodyType, dietaryRestrictions = dietaryRestrictions, allergies = allergies,
    medicalConditions = medicalConditions, bmi = bmi, bmr = bmr, tdee = tdee,
    dailyCalories = dailyCalories, proteinGrams = proteinGrams, carbGrams = carbGrams,
    fatGrams = fatGrams, fiberGrams = fiberGrams, calorieStreak = calorieStreak,
    lastStreakDate = lastStreakDate,
)

fun UserStats.toDto() = ProfileDto(
    firstName = firstName, lastName = lastName, age = age, gender = gender,
    height = height, weight = weight, activityLevel = activityLevel,
    workoutsPerWeek = workoutsPerWeek, goal = goal, goalRhythm = goalRhythm,
    bodyType = bodyType, dietaryRestrictions = dietaryRestrictions, allergies = allergies,
    medicalConditions = medicalConditions, bmi = bmi, bmr = bmr, tdee = tdee,
    dailyCalories = dailyCalories, proteinGrams = proteinGrams, carbGrams = carbGrams,
    fatGrams = fatGrams, fiberGrams = fiberGrams, calorieStreak = calorieStreak,
    lastStreakDate = lastStreakDate,
)

/** Serverul nu stie "ziua" mesei, doar momentul ei; ziua este cea pentru care am cerut lista. */
fun MealDto.toModel(date: String) = Meal(
    id = id ?: UUID.randomUUID().toString(),
    name = name, grams = grams, calories = calories, protein = protein,
    carbs = carbs, fats = fats, type = type, date = date, timestamp = timestamp,
)

fun Meal.toDto() = MealDto(
    id = id, name = name, grams = grams, calories = calories, protein = protein,
    carbs = carbs, fats = fats, type = type, timestamp = timestamp,
)

fun RecipeDto.toModel(currentUserId: String?) = Recipe(
    id = id ?: UUID.randomUUID().toString(),
    name = name, calories = calories, protein = protein, carbs = carbs, fats = fats,
    category = category, ingredients = ingredients, instructions = instructions,
    difficulty = difficulty, prepTime = prepTime,
    isOwn = currentUserId != null && authorUid == currentUserId,
)

fun Recipe.toDto() = RecipeDto(
    id = id, name = name, calories = calories, protein = protein, carbs = carbs, fats = fats,
    category = category, ingredients = ingredients, instructions = instructions,
    difficulty = difficulty, prepTime = prepTime,
)

/** Transforma un exercitiu din baza publica intr-un antrenament (seturi/repetari aleatoare). */
fun ExerciseDto.toWorkout(): Workout {
    val firstInstruction = instructions.firstOrNull().orEmpty().ifBlank { "Nu exista descriere." }
    val isTimed = listOf("stretch", "yoga", "cardio").any { category.lowercase().contains(it) }
    val reps = if (isTimed) listOf("30s", "45s", "60s").random() else "${listOf(8, 10, 12, 15).random()} reps"
    val difficulty = when (level.lowercase()) {
        "beginner" -> "Beginner"
        "expert" -> "Expert"
        else -> "Intermediate"
    }
    return Workout(
        id = id.ifBlank { UUID.randomUUID().toString() },
        name = name,
        description = "${(3..5).random()} sets x $reps | ${firstInstruction.take(100)}",
        category = category.replaceFirstChar { it.titlecase(Locale.ROOT) },
        durationMin = when (difficulty) { "Beginner" -> 10; "Intermediate" -> 15; else -> 20 },
        difficulty = difficulty,
    )
}
