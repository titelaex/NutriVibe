package com.unitbv.fmi.fitnessapp.data.remote

import com.unitbv.fmi.fitnessapp.data.remote.dto.ExerciseDto
import com.unitbv.fmi.fitnessapp.data.remote.dto.RecipeDto
import com.unitbv.fmi.fitnessapp.models.Meal
import com.unitbv.fmi.fitnessapp.models.UserStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiMappersTest {

    @Test
    fun `masa pastreaza id-ul la dus-intors prin DTO`() {
        val meal = Meal(id = "abc-123", name = "Omleta", grams = 150, calories = 320, date = "2026-12-20", timestamp = 1_000L)
        assertEquals(meal, meal.toDto().toModel("2026-12-20"))
    }

    @Test
    fun `profilul se converteste fara pierderi`() {
        val stats = UserStats(firstName = "Ana", age = 22, height = 165f, weight = 60f, dailyCalories = 2100, calorieStreak = 3)
        assertEquals(stats, stats.toDto().toModel())
    }

    @Test
    fun `reteta e marcata ca proprie doar pentru autor`() {
        val dto = RecipeDto(id = "r1", authorUid = "user-a", name = "Salata", calories = 200)
        assertTrue(dto.toModel("user-a").isOwn)
        assertFalse(dto.toModel("user-b").isOwn)
        assertFalse(dto.toModel(null).isOwn)
    }

    @Test
    fun `exercitiul devine antrenament cu dificultate tradusa`() {
        val workout = ExerciseDto(id = "e1", name = "Plank", category = "stretching", level = "expert").toWorkout()
        assertEquals("Expert", workout.difficulty)
        assertEquals(20, workout.durationMin)
        assertEquals("Stretching", workout.category)
        assertTrue(workout.description.contains("Nu exista descriere."))
    }
}
