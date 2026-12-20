package com.unitbv.fmi.fitnessapp.models

data class Recipe(
    val id: String = "",
    val name: String = "",
    val calories: Int = 0,
    val protein: Int = 0,
    val carbs: Int = 0,
    val fats: Int = 0,
    val category: String = RecipeCategory.BREAKFAST,
    val ingredients: List<String> = emptyList(),
    val instructions: String = "",
    val difficulty: String = "Ușor",
    val prepTime: Int = 15,
    /** true pentru retetele create de utilizatorul curent (doar pe acestea le poate edita/sterge) */
    val isOwn: Boolean = false
)

object RecipeCategory {
    const val BREAKFAST = "Mic dejun"
    const val LUNCH = "Prânz"
    const val DINNER = "Cină"
    const val SNACKS = "Snacks"
    val all = listOf(BREAKFAST, LUNCH, DINNER, SNACKS)
}
