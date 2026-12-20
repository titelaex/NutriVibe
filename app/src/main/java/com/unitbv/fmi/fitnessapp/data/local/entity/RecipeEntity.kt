package com.unitbv.fmi.fitnessapp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.unitbv.fmi.fitnessapp.models.Recipe

/**
 * Tabela "recipes". Lista de ingrediente se salveaza ca text (un ingredient pe linie),
 * ca sa nu avem nevoie de un TypeConverter.
 */
@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fats: Int,
    val category: String,
    val ingredients: String,
    val instructions: String,
    val difficulty: String,
    @ColumnInfo(name = "prep_time") val prepTime: Int,
    @ColumnInfo(name = "is_own") val isOwn: Boolean = false
)

fun RecipeEntity.toModel() = Recipe(
    id = id, name = name, calories = calories, protein = protein, carbs = carbs, fats = fats,
    category = category,
    ingredients = ingredients.lines().filter { it.isNotBlank() },
    instructions = instructions, difficulty = difficulty, prepTime = prepTime, isOwn = isOwn
)

fun Recipe.toEntity() = RecipeEntity(
    id = id, name = name, calories = calories, protein = protein, carbs = carbs, fats = fats,
    category = category, ingredients = ingredients.joinToString("\n"),
    instructions = instructions, difficulty = difficulty, prepTime = prepTime, isOwn = isOwn
)
