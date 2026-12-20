package com.unitbv.fmi.fitnessapp.di

import android.content.Context
import com.unitbv.fmi.fitnessapp.data.NetworkMonitor
import com.unitbv.fmi.fitnessapp.data.local.AppDatabase
import com.unitbv.fmi.fitnessapp.data.remote.HttpWorkoutDataSource
import com.unitbv.fmi.fitnessapp.data.remote.firestore.FirestoreMealDataSource
import com.unitbv.fmi.fitnessapp.data.remote.firestore.FirestoreProfileDataSource
import com.unitbv.fmi.fitnessapp.data.remote.firestore.FirestoreRecipeDataSource
import com.unitbv.fmi.fitnessapp.data.repository.AuthRepository
import com.unitbv.fmi.fitnessapp.data.repository.FirebaseAuthRepository
import com.unitbv.fmi.fitnessapp.data.repository.MealRepository
import com.unitbv.fmi.fitnessapp.data.repository.ProfileRepository
import com.unitbv.fmi.fitnessapp.data.repository.RecipeRepository
import com.unitbv.fmi.fitnessapp.data.repository.UserPreferencesRepository
import com.unitbv.fmi.fitnessapp.data.repository.WorkoutRepository

/**
 * Dependency Injection manual: un singur loc unde se construiesc obiectele aplicatiei.
 * Traieste cat traieste procesul (e creat in NutriVibeApp.onCreate), deci baza de date
 * si repository-urile sunt singleton-uri. `by lazy` = obiectul se creeaza la prima folosire.
 *
 * Pentru trecerea la serverul Ktor se inlocuiesc doar sursele remote de mai jos
 * (Firestore* / HttpWorkoutDataSource) cu implementarile Retrofit.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database by lazy { AppDatabase.build(appContext) }

    val networkMonitor by lazy { NetworkMonitor(appContext) }

    val authRepository: AuthRepository by lazy { FirebaseAuthRepository() }

    val profileRepository by lazy {
        ProfileRepository(database.profileDao(), FirestoreProfileDataSource(), authRepository)
    }

    val mealRepository by lazy {
        MealRepository(database.mealDao(), FirestoreMealDataSource(), authRepository)
    }

    val recipeRepository by lazy {
        RecipeRepository(database.recipeDao(), FirestoreRecipeDataSource(), authRepository)
    }

    private val prefs by lazy { appContext.getSharedPreferences("fitness_prefs", Context.MODE_PRIVATE) }

    val workoutRepository by lazy {
        WorkoutRepository(database.workoutDao(), HttpWorkoutDataSource(), prefs)
    }

    val userPreferences by lazy { UserPreferencesRepository(prefs) }
}
