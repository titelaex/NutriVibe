package com.unitbv.fmi.fitnessapp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.unitbv.fmi.fitnessapp.models.UserStats

/** Tabela "profiles": cate un rand per utilizator (cheia = uid-ul Firebase). */
@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey @ColumnInfo(name = "user_id") val userId: String,
    @ColumnInfo(name = "first_name") val firstName: String,
    @ColumnInfo(name = "last_name") val lastName: String,
    val age: Int,
    val gender: String,
    val height: Float,
    val weight: Float,
    @ColumnInfo(name = "activity_level") val activityLevel: String,
    val goal: String,
    @ColumnInfo(name = "body_type") val bodyType: String,
    val bmi: Float,
    val bmr: Int,
    val tdee: Int,
    @ColumnInfo(name = "daily_calories") val dailyCalories: Int,
    @ColumnInfo(name = "protein_grams") val proteinGrams: Int,
    @ColumnInfo(name = "carb_grams") val carbGrams: Int,
    @ColumnInfo(name = "fat_grams") val fatGrams: Int,
    @ColumnInfo(name = "fiber_grams") val fiberGrams: Int,
    @ColumnInfo(name = "calorie_streak") val calorieStreak: Int,
    @ColumnInfo(name = "last_streak_date") val lastStreakDate: String
)

fun ProfileEntity.toModel() = UserStats(
    firstName = firstName, lastName = lastName, age = age, gender = gender, height = height,
    weight = weight, activityLevel = activityLevel, goal = goal, bodyType = bodyType, bmi = bmi,
    bmr = bmr, tdee = tdee, dailyCalories = dailyCalories, proteinGrams = proteinGrams,
    carbGrams = carbGrams, fatGrams = fatGrams, fiberGrams = fiberGrams,
    calorieStreak = calorieStreak, lastStreakDate = lastStreakDate
)

fun UserStats.toEntity(userId: String) = ProfileEntity(
    userId = userId, firstName = firstName, lastName = lastName, age = age, gender = gender,
    height = height, weight = weight, activityLevel = activityLevel, goal = goal,
    bodyType = bodyType, bmi = bmi, bmr = bmr, tdee = tdee, dailyCalories = dailyCalories,
    proteinGrams = proteinGrams, carbGrams = carbGrams, fatGrams = fatGrams,
    fiberGrams = fiberGrams, calorieStreak = calorieStreak, lastStreakDate = lastStreakDate
)
