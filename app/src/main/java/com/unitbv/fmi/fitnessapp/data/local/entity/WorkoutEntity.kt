package com.unitbv.fmi.fitnessapp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.unitbv.fmi.fitnessapp.models.Workout

/** Tabela "workouts": antrenamentul zilei, generat din API-ul de exercitii si pastrat offline. */
@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val category: String,
    @ColumnInfo(name = "duration_min") val durationMin: Int,
    val difficulty: String,
    val completed: Boolean = false
)

fun WorkoutEntity.toModel() = Workout(id, name, description, category, durationMin, difficulty, completed)

fun Workout.toEntity() = WorkoutEntity(id, name, description, category, durationMin, difficulty, completed)
