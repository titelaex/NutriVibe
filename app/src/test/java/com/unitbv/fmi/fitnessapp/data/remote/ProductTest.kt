package com.unitbv.fmi.fitnessapp.data.remote

import com.unitbv.fmi.fitnessapp.data.repository.Product
import com.unitbv.fmi.fitnessapp.ui.dashboard.MealForm
import org.junit.Assert.assertEquals
import org.junit.Test

class ProductTest {
    private val iaurt = Product("5941234567890", "Iaurt grecesc", caloriesPer100g = 120, proteinPer100g = 10, carbsPer100g = 4, fatsPer100g = 7)

    @Test
    fun `valorile se scaleaza dupa gramaj`() {
        assertEquals(180, iaurt.caloriesFor(150))
        assertEquals(15, iaurt.proteinFor(150))
        assertEquals(0, iaurt.fatsFor(0))
    }

    @Test
    fun `formularul se completeaza din produs si se recalculeaza la schimbarea gramajului`() {
        val form = MealForm().withProduct(iaurt)
        assertEquals("Iaurt grecesc", form.name)
        assertEquals("100", form.grams)
        assertEquals("120", form.calories)

        val changed = form.withGrams("200")
        assertEquals("240", changed.calories)
        assertEquals("20", changed.protein)
    }
}
