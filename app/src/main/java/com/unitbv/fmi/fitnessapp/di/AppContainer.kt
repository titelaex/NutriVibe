package com.unitbv.fmi.fitnessapp.di

import android.content.Context
import com.unitbv.fmi.fitnessapp.data.NetworkMonitor
import com.unitbv.fmi.fitnessapp.data.local.AppDatabase
import com.unitbv.fmi.fitnessapp.data.remote.ApiMealDataSource
import com.unitbv.fmi.fitnessapp.data.remote.ApiProfileDataSource
import com.unitbv.fmi.fitnessapp.data.remote.ApiRecipeDataSource
import com.unitbv.fmi.fitnessapp.data.remote.ApiWorkoutDataSource
import com.unitbv.fmi.fitnessapp.data.remote.NetworkModule
import com.unitbv.fmi.fitnessapp.data.repository.AuthRepository
import com.unitbv.fmi.fitnessapp.data.repository.FirebaseAuthRepository
import com.unitbv.fmi.fitnessapp.data.repository.MealRepository
import com.unitbv.fmi.fitnessapp.data.repository.ProductRepository
import com.unitbv.fmi.fitnessapp.data.repository.ProfileRepository
import com.unitbv.fmi.fitnessapp.data.repository.RecipeRepository
import com.unitbv.fmi.fitnessapp.data.repository.UserPreferencesRepository
import com.unitbv.fmi.fitnessapp.data.repository.WorkoutRepository

/**
 * Dependency Injection manual: un singur loc unde se construiesc obiectele aplicatiei.
 * Traieste cat traieste procesul (e creat in NutriVibeApp.onCreate), deci baza de date
 * si repository-urile sunt singleton-uri. `by lazy` = obiectul se creeaza la prima folosire.
 *
 * Sursele remote folosesc Retrofit: serverul nostru Ktor (profil, mese, retete)
 * si API-urile publice pentru exercitii si citate. Repository-urile nu stiu de Retrofit,
 * depind doar de interfetele din RemoteDataSources.kt.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database by lazy { AppDatabase.build(appContext) }

    val networkMonitor by lazy { NetworkMonitor(appContext) }

    val authRepository: AuthRepository by lazy { FirebaseAuthRepository() }

    val profileRepository by lazy {
        ProfileRepository(database.profileDao(), ApiProfileDataSource(NetworkModule.api), authRepository)
    }

    val mealRepository by lazy {
        MealRepository(database.mealDao(), ApiMealDataSource(NetworkModule.api), authRepository)
    }

    val recipeRepository by lazy {
        RecipeRepository(
            database.recipeDao(),
            ApiRecipeDataSource(NetworkModule.api) { authRepository.currentUserId },
            authRepository
        )
    }

    val productRepository by lazy { ProductRepository(NetworkModule.api) }

    private val prefs by lazy { appContext.getSharedPreferences("fitness_prefs", Context.MODE_PRIVATE) }

    val workoutRepository by lazy {
        WorkoutRepository(database.workoutDao(), ApiWorkoutDataSource(NetworkModule.exerciseApi, NetworkModule.quoteApi), prefs)
    }

    val userPreferences by lazy { UserPreferencesRepository(prefs) }
}
