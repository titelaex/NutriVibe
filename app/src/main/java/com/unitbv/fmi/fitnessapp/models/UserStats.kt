package com.unitbv.fmi.fitnessapp.models

/**
 * Profilul utilizatorului + rezultatele calculate (BMR, TDEE, macro-uri).
 * Campurile au valori implicite, ca un profil partial (ex. in onboarding) sa poata fi construit usor.
 */
data class UserStats(
    val firstName: String = "",
    val lastName: String = "",
    val age: Int = 0,
    val gender: String = "", // "Masculin", "Feminin"
    val height: Float = 0f, // cm
    val weight: Float = 0f, // kg
    val activityLevel: String = "", // "Sedentar", "Ușor activ", "Moderat", "Foarte activ"
    val workoutsPerWeek: Int = 0,
    val goal: String = "", // "Slăbire", "Menținere", "Creștere masă"
    val goalRhythm: Float = 0f,
    val bodyType: String = "", // "Ectomorf", "Mezomorf", "Endomorf"
    val dietaryRestrictions: String = "",
    val allergies: String = "",
    val medicalConditions: String = "",

    // rezultate
    val bmi: Float = 0f,
    val bmr: Int = 0,
    val tdee: Int = 0,
    val dailyCalories: Int = 0,
    val proteinGrams: Int = 0,
    val carbGrams: Int = 0,
    val fatGrams: Int = 0,
    val fiberGrams: Int = 0,
    val calorieStreak: Int = 0,
    val lastStreakDate: String = ""
)
