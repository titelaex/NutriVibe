package com.unitbv.fmi.fitnessapp.data.remote

import com.unitbv.fmi.fitnessapp.models.Meal
import com.unitbv.fmi.fitnessapp.models.Recipe
import com.unitbv.fmi.fitnessapp.models.UserStats
import com.unitbv.fmi.fitnessapp.models.Workout

/*
 * Contractele sursei de date de la distanta. Repository-urile depind DOAR de aceste interfete,
 * nu de Firestore / Retrofit. Implementarea curenta (Firestore + HttpURLConnection) poate fi
 * inlocuita cu clientul Retrofit catre serverul Ktor schimband o singura linie in AppContainer.
 *
 * Toate functiile sunt suspend si arunca exceptie la eroare de retea; repository-ul decide
 * ce face cu eroarea (de obicei: pastreaza datele din Room si raporteaza eroarea catre UI).
 */

interface ProfileRemoteDataSource {
    /** null daca utilizatorul nu are inca profil (nu a terminat onboarding-ul). */
    suspend fun getProfile(userId: String): UserStats?
    suspend fun saveProfile(userId: String, profile: UserStats)
}

interface MealRemoteDataSource {
    suspend fun getMeals(userId: String, date: String): List<Meal>
    suspend fun saveMeal(userId: String, meal: Meal)
    suspend fun deleteMeal(userId: String, mealId: String)
}

interface RecipeRemoteDataSource {
    /** Intoarce perechi (reteta, id-ul autorului). */
    suspend fun getRecipes(): List<Pair<Recipe, String>>
    suspend fun saveRecipe(authorId: String, recipe: Recipe)
    suspend fun deleteRecipe(recipeId: String)
}

data class Quote(val text: String, val author: String)

interface WorkoutRemoteDataSource {
    suspend fun getRandomWorkouts(count: Int): List<Workout>
    suspend fun getQuoteOfTheDay(): Quote
}
