package com.unitbv.fmi.fitnessapp.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.unitbv.fmi.fitnessapp.ui.common.OfflineBanner
import com.unitbv.fmi.fitnessapp.ui.dashboard.DashboardRoute
import com.unitbv.fmi.fitnessapp.ui.login.LoginRoute
import com.unitbv.fmi.fitnessapp.ui.onboarding.OnboardingRoute
import com.unitbv.fmi.fitnessapp.ui.profile.ProfileRoute
import com.unitbv.fmi.fitnessapp.ui.recipedetail.RecipeDetailRoute
import com.unitbv.fmi.fitnessapp.ui.recipes.RecipesRoute
import com.unitbv.fmi.fitnessapp.ui.workouts.WorkoutsRoute

/**
 * Graful de navigatie. Toata logica de backstack sta AICI; ViewModel-urile doar emit
 * evenimente, iar Route-urile primesc lambda-uri.
 *
 * NavigationSuiteScaffold alege automat bara de jos (telefon portret) sau NavigationRail
 * (landscape / tableta) in functie de dimensiunea ferestrei.
 */
@Composable
fun MainNavigation(isOnline: Boolean, navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isTopLevel = TopLevelDestination.entries.any { currentDestination.isOn(it) }

    val adaptiveType = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(currentWindowAdaptiveInfo())

    NavigationSuiteScaffold(
        layoutType = if (isTopLevel) adaptiveType else NavigationSuiteType.None,
        navigationSuiteItems = {
            TopLevelDestination.entries.forEach { destination ->
                val selected = currentDestination.isOn(destination)
                item(
                    selected = selected,
                    onClick = { navController.navigateToTopLevel(destination) },
                    icon = {
                        Icon(
                            if (selected) destination.selectedIcon else destination.unselectedIcon,
                            contentDescription = destination.label
                        )
                    },
                    label = { Text(destination.label) }
                )
            }
        }
    ) {
        Column {
            AnimatedVisibility(visible = !isOnline) { OfflineBanner(Modifier.statusBarsPadding()) }
            NavGraph(navController)
        }
    }
}

@Composable
private fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Login,
        enterTransition = { fadeIn(tween(300)) },
        exitTransition = { fadeOut(tween(200)) }
    ) {
        composable<Login> {
            LoginRoute(
                // popUpTo(Login) inclusive: Login dispare din stiva, "Back" din Dashboard inchide aplicatia
                onNavigateToDashboard = {
                    navController.navigate(Dashboard) { popUpTo<Login> { inclusive = true } }
                },
                onNavigateToOnboarding = {
                    navController.navigate(Onboarding) { popUpTo<Login> { inclusive = true } }
                }
            )
        }
        composable<Onboarding> {
            OnboardingRoute(
                onFinished = { navController.navigate(Dashboard) { popUpTo<Onboarding> { inclusive = true } } }
            )
        }
        composable<Dashboard> { DashboardRoute() }
        composable<Recipes> {
            RecipesRoute(
                onRecipeClick = { id ->
                    // launchSingleTop: un dublu-click nu pune de doua ori acelasi ecran in stiva
                    navController.navigate(RecipeDetail(recipeId = id)) { launchSingleTop = true }
                }
            )
        }
        composable<RecipeDetail> {
            // dropUnlessResumed: ignora click-urile repetate pe "Back" in timpul animatiei
            RecipeDetailRoute(onBack = dropUnlessResumed { navController.popBackStack() })
        }
        composable<Workouts> { WorkoutsRoute() }
        composable<Profile> {
            ProfileRoute(
                onLoggedOut = {
                    // la logout golim TOATA stiva: nu se mai poate reveni cu Back in cont
                    navController.navigate(Login) { popUpTo(navController.graph.id) { inclusive = true } }
                }
            )
        }
    }
}

private fun NavDestination?.isOn(destination: TopLevelDestination): Boolean =
    this?.hierarchy?.any { it.hasRoute(destination.route::class) } == true

/**
 * Navigare intre tab-uri fara duplicate in stiva:
 * - popUpTo(Dashboard) + saveState: pastram doar Dashboard dedesubt si salvam starea tab-ului curent
 * - launchSingleTop: nu cream o noua instanta daca suntem deja pe tab
 * - restoreState: revenim la starea salvata a tab-ului (scroll, sub-ecrane)
 */
private fun NavHostController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo<Dashboard> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
