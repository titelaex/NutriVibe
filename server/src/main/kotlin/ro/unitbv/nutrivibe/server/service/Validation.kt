package ro.unitbv.nutrivibe.server.service

import ro.unitbv.nutrivibe.server.model.MealDto
import ro.unitbv.nutrivibe.server.model.ProfileDto
import ro.unitbv.nutrivibe.server.model.RecipeDto
import ro.unitbv.nutrivibe.server.plugins.ValidationException

/** Reguli de validare pe server: nu ne bazam doar pe validarea din aplicatie. */
object Validation {
    private fun require(condition: Boolean, message: String) {
        if (!condition) throw ValidationException(message)
    }

    fun profile(p: ProfileDto) {
        require(p.firstName.isNotBlank(), "Prenumele este obligatoriu")
        require(p.age in 10..120, "Varsta trebuie sa fie intre 10 si 120 de ani")
        require(p.height in 100f..250f, "Inaltimea trebuie sa fie intre 100 si 250 cm")
        require(p.weight in 30f..300f, "Greutatea trebuie sa fie intre 30 si 300 kg")
        require(p.gender in setOf("Masculin", "Feminin"), "Gen invalid")
    }

    fun meal(m: MealDto) {
        require(m.name.isNotBlank(), "Numele mesei este obligatoriu")
        require(m.calories in 0..10_000, "Caloriile trebuie sa fie intre 0 si 10000")
        require(m.grams >= 0 && m.protein >= 0 && m.carbs >= 0 && m.fats >= 0, "Valorile nu pot fi negative")
        require(m.timestamp > 0, "Data mesei lipseste")
    }

    fun recipe(r: RecipeDto) {
        require(r.name.isNotBlank(), "Numele retetei este obligatoriu")
        require(r.calories in 0..10_000, "Caloriile trebuie sa fie intre 0 si 10000")
        require(r.prepTime in 0..1_440, "Timpul de preparare este invalid")
    }
}
