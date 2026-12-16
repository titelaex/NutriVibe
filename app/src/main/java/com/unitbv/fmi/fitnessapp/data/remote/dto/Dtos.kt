package com.unitbv.fmi.fitnessapp.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Obiectele JSON primite/trimise catre serverul Ktor. Trebuie sa aiba aceleasi
 * nume de campuri ca in server (server/.../model/Dtos.kt).
 * @Serializable genereaza la compilare codul de (de)serializare, fara reflexie.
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

@Serializable
data class MealDto(
    val id: Long? = null,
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
    val id: Long? = null,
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

/** Corpul trimis de server la erori (vezi StatusPages pe server). */
@Serializable
data class ErrorDto(val error: String)
