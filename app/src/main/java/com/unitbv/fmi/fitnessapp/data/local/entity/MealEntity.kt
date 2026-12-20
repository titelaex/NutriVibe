package com.unitbv.fmi.fitnessapp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.unitbv.fmi.fitnessapp.models.Meal

/**
 * Tabela "meals". @Entity spune lui Room sa genereze tabela, @PrimaryKey cheia primara,
 * iar @Index pe (userId, date) face rapida interogarea "mesele utilizatorului X din ziua Y".
 *
 * @param synced false daca masa a fost salvata doar local (ex. in mod avion) si trebuie
 *               trimisa la server la urmatorul refresh.
 */
@Entity(tableName = "meals", indices = [Index(value = ["user_id", "date"])])
data class MealEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "user_id") val userId: String,
    val name: String,
    val grams: Int,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fats: Int,
    val type: String,
    val date: String,
    val timestamp: Long,
    val synced: Boolean = true
)

fun MealEntity.toModel() = Meal(
    id = id, name = name, grams = grams, calories = calories, protein = protein,
    carbs = carbs, fats = fats, type = type, date = date, timestamp = timestamp
)

fun Meal.toEntity(userId: String, synced: Boolean) = MealEntity(
    id = id, userId = userId, name = name, grams = grams, calories = calories, protein = protein,
    carbs = carbs, fats = fats, type = type, date = date, timestamp = timestamp, synced = synced
)
