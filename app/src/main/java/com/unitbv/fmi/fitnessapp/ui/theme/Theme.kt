package com.unitbv.fmi.fitnessapp.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = SageGreen,
    onPrimary = DarkPine,
    primaryContainer = DarkCard,
    onPrimaryContainer = MintGreen,
    secondary = LightSage,
    onSecondary = DarkPine,
    secondaryContainer = DarkSurface,
    onSecondaryContainer = MintGreen,
    tertiary = CalorieAmber,
    onTertiary = Color.Black,
    tertiaryContainer = CalorieAmberDark,
    onTertiaryContainer = CalorieAmberLight,
    background = DarkPine,
    onBackground = SandCream,
    surface = DarkSurface,
    onSurface = SandCream,
    surfaceVariant = DarkCard,
    onSurfaceVariant = Color(0xFFB5C9BE),
    surfaceContainer = DarkSurface,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorContainerLight,
    outline = Color(0xFF4F7A62),
    outlineVariant = Color(0xFF335741)
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = MintGreen,
    onPrimaryContainer = ForestGreen,
    secondary = OliveGreen,
    onSecondary = Color.White,
    secondaryContainer = SandCream,
    onSecondaryContainer = ForestGreen,
    tertiary = CalorieAmber,
    onTertiary = Color.White,
    tertiaryContainer = CalorieAmberLight,
    onTertiaryContainer = Color(0xFF5C3A00),
    background = WarmWhite,
    onBackground = DarkPine,
    surface = Color.White,
    onSurface = DarkPine,
    surfaceVariant = SandCream,
    onSurfaceVariant = Color(0xFF3F5A49),
    surfaceContainer = SandCream,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF5C1F12),
    outline = Color(0xFF759982),
    outlineVariant = Color(0xFFC9DCCF)
)

/**
 * Culori "semantice" pe care Material 3 nu le are (macro-uri, succes).
 * Au varianta light si dark si se citesc cu MaterialTheme.nutriColors.
 */
@Immutable
data class NutriColors(
    val calories: Color,
    val caloriesContainer: Color,
    val protein: Color,
    val proteinContainer: Color,
    val carbs: Color,
    val carbsContainer: Color,
    val fats: Color,
    val fatsContainer: Color,
    val success: Color
)

private val LightNutriColors = NutriColors(
    calories = CalorieAmber, caloriesContainer = CalorieAmberLight,
    protein = ProteinCoral, proteinContainer = ProteinCoralLight,
    carbs = Color(0xFF1F9A92), carbsContainer = CarbsTealLight,
    fats = Color(0xFFE07A50), fatsContainer = FatsOrangeLight,
    success = SuccessGreen
)

private val DarkNutriColors = NutriColors(
    calories = CalorieAmber, caloriesContainer = CalorieAmberDark,
    protein = ProteinCoral, proteinContainer = ProteinCoralDark,
    carbs = CarbsTeal, carbsContainer = CarbsTealDark,
    fats = FatsOrange, fatsContainer = FatsOrangeDark,
    success = LightSage
)

private val LocalNutriColors = staticCompositionLocalOf { LightNutriColors }

/** Acces: MaterialTheme.nutriColors.protein etc. */
val MaterialTheme.nutriColors: NutriColors
    @Composable get() = LocalNutriColors.current

@Composable
fun UnitBvFMI2026Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val nutriColors = if (darkTheme) DarkNutriColors else LightNutriColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            // edge-to-edge: bara de status e transparenta; alegem doar culoarea iconitelor
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalNutriColors provides nutriColors) {
        MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
    }
}
