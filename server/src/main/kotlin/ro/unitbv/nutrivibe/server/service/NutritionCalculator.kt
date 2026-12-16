package ro.unitbv.nutrivibe.server.service

import ro.unitbv.nutrivibe.server.model.ProfileDto
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Logica de business mutata din aplicatie pe server: din datele profilului
 * calculeaza BMI, BMR (Mifflin-St Jeor), TDEE si necesarul zilnic de macronutrienti.
 */
object NutritionCalculator {

    fun bmi(weightKg: Float, heightCm: Float): Float {
        val heightM = heightCm / 100f
        return weightKg / heightM.pow(2)
    }

    fun calculate(profile: ProfileDto): ProfileDto {
        // BMR: caloriile arse in repaus
        val bmr = if (profile.gender == "Masculin") {
            10 * profile.weight + 6.25 * profile.height - 5 * profile.age + 5
        } else {
            10 * profile.weight + 6.25 * profile.height - 5 * profile.age - 161
        }

        // PAL: factorul de activitate fizica
        val pal = when (profile.activityLevel) {
            "Sedentar" -> 1.2
            "Ușor activ" -> 1.375
            "Moderat" -> 1.55
            "Foarte activ" -> 1.725
            else -> 1.2
        }

        var tdee = bmr * pal
        when (profile.bodyType) {
            "Ectomorf" -> tdee *= 1.10
            "Endomorf" -> tdee *= 0.95
        }

        val target = when (profile.goal) {
            "Slăbire" -> tdee - 500.0
            "Creștere masă" -> tdee * 1.15
            else -> tdee
        }

        // procente carbohidrati / proteine / grasimi in functie de somatotip
        val (carbPct, proteinPct, fatPct) = when (profile.bodyType) {
            "Ectomorf" -> Triple(0.55, 0.25, 0.20)
            "Endomorf" -> Triple(0.25, 0.40, 0.35)
            else -> Triple(0.40, 0.30, 0.30)
        }

        return profile.copy(
            bmi = bmi(profile.weight, profile.height),
            bmr = bmr.roundToInt(),
            tdee = tdee.roundToInt(),
            dailyCalories = target.roundToInt(),
            proteinGrams = (target * proteinPct / 4).roundToInt(),
            carbGrams = (target * carbPct / 4).roundToInt(),
            fatGrams = (target * fatPct / 9).roundToInt(),
            fiberGrams = (target / 1000 * 14).roundToInt(),
        )
    }
}
