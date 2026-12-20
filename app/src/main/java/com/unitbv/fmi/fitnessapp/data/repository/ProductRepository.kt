package com.unitbv.fmi.fitnessapp.data.repository

import com.unitbv.fmi.fitnessapp.data.remote.ApiException
import com.unitbv.fmi.fitnessapp.data.remote.NutriVibeApi
import com.unitbv.fmi.fitnessapp.data.remote.safeApiCall
import kotlin.math.roundToInt

/** Produs scanat, cu valorile la 100 g. */
data class Product(
    val barcode: String,
    val name: String,
    val caloriesPer100g: Int,
    val proteinPer100g: Int,
    val carbsPer100g: Int,
    val fatsPer100g: Int,
) {
    /** Valorile pentru o anumita cantitate: (valoare la 100 g) * grame / 100. */
    fun caloriesFor(grams: Int) = scale(caloriesPer100g, grams)
    fun proteinFor(grams: Int) = scale(proteinPer100g, grams)
    fun carbsFor(grams: Int) = scale(carbsPer100g, grams)
    fun fatsFor(grams: Int) = scale(fatsPer100g, grams)

    private fun scale(per100g: Int, grams: Int) = (per100g * grams / 100.0).roundToInt()
}

class ProductRepository(private val api: NutriVibeApi) {

    /** Cere serverului Ktor datele produsului (serverul intreaba OpenFoodFacts). */
    suspend fun getByBarcode(barcode: String): Product = try {
        val dto = safeApiCall { api.getProduct(barcode) }
        Product(dto.barcode, dto.name, dto.caloriesPer100g, dto.proteinPer100g, dto.carbsPer100g, dto.fatsPer100g)
    } catch (e: ApiException) {
        if (e.statusCode == 404) throw ApiException("Produsul cu codul $barcode nu a fost găsit.", 404, e) else throw e
    }
}
