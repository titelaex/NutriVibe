package com.unitbv.fmi.fitnessapp.logic

import com.unitbv.fmi.fitnessapp.models.UserStats
import org.junit.Assert.assertEquals
import org.junit.Test

class FitnessCalculatorTest {

    @Test fun `BMR Mifflin-St Jeor pentru barbat`() {
        // 10*80 + 6.25*180 - 5*30 + 5 = 1780
        val stats = UserStats(gender = "Masculin", weight = 80f, height = 180f, age = 30, activityLevel = "Sedentar", goal = "Menținere", bodyType = "Mezomorf")
        val result = FitnessCalculator.calculateMacros(stats)
        assertEquals(1780, result.bmr)
        assertEquals((1780 * 1.2).toInt(), result.tdee)
    }

    @Test fun `slabirea scade 500 kcal`() {
        val stats = UserStats(gender = "Feminin", weight = 60f, height = 165f, age = 25, activityLevel = "Moderat", goal = "Slăbire", bodyType = "Mezomorf")
        val result = FitnessCalculator.calculateMacros(stats)
        assertEquals((result.tdee - 500).toDouble(), result.dailyCalories.toDouble(), 1.0)
    }
}
