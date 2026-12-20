package com.unitbv.fmi.fitnessapp.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

/*
 * Rute TYPE-SAFE (Navigation Compose 2.8+). Fiecare destinatie e un tip @Serializable:
 * - object  = ecran fara argumente
 * - data class = ecran cu argumente; compilatorul verifica tipul si prezenta lor.
 * Biblioteca serializeaza automat obiectul in ruta si inapoi (toRoute<RecipeDetail>()).
 * Parola NU mai circula prin navigare: contul se creeaza in LoginViewModel.
 */

@Serializable data object Login
@Serializable data object Onboarding
@Serializable data object Dashboard
@Serializable data object Recipes
@Serializable data object Workouts
@Serializable data object Profile
@Serializable data class RecipeDetail(val recipeId: String)

/** Destinatiile de nivel superior (bara de navigare / rail). */
enum class TopLevelDestination(
    val route: Any,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(Dashboard, "Acasă", Icons.Filled.Home, Icons.Outlined.Home),
    RECIPES(Recipes, "Rețete", Icons.Filled.Restaurant, Icons.Outlined.Restaurant),
    WORKOUTS(Workouts, "Exerciții", Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter),
    PROFILE(Profile, "Profil", Icons.Filled.Person, Icons.Outlined.Person)
}
