package com.unitbv.fmi.fitnessapp.models

/**
 * Model de domeniu pentru o masa din jurnal.
 * Este imutabil (val) - orice modificare se face prin copy(), ca starea UI sa ramana predictibila.
 *
 * @param date ziua mesei in format ISO (yyyy-MM-dd), folosita pentru filtrarea pe zile
 * @param timestamp momentul adaugarii (epoch millis), folosit pentru ordonare
 */
data class Meal(
    val id: String = "",
    val name: String = "",
    val grams: Int = 0,
    val calories: Int = 0,
    val protein: Int = 0,
    val carbs: Int = 0,
    val fats: Int = 0,
    val type: String = MealType.LUNCH,
    val date: String = "",
    val timestamp: Long = 0L
)

object MealType {
    const val BREAKFAST = "Mic Dejun"
    const val LUNCH = "Prânz"
    const val DINNER = "Cină"
    const val SNACK = "Gustare"
    val all = listOf(BREAKFAST, LUNCH, DINNER, SNACK)
}
