package com.unitbv.fmi.fitnessapp.data.repository

import android.content.SharedPreferences
import androidx.core.content.edit
import com.unitbv.fmi.fitnessapp.data.local.dao.WorkoutDao
import com.unitbv.fmi.fitnessapp.data.local.entity.toEntity
import com.unitbv.fmi.fitnessapp.data.local.entity.toModel
import com.unitbv.fmi.fitnessapp.data.remote.ApiWorkoutDataSource
import com.unitbv.fmi.fitnessapp.data.remote.Quote
import com.unitbv.fmi.fitnessapp.data.remote.WorkoutRemoteDataSource
import com.unitbv.fmi.fitnessapp.models.Workout
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class WorkoutRepository(
    private val dao: WorkoutDao,
    private val remote: WorkoutRemoteDataSource,
    private val prefs: SharedPreferences
) {
    fun observeWorkouts(): Flow<List<Workout>> = dao.observeAll().map { list -> list.map { it.toModel() } }

    /** Antrenamentul se regenereaza o data pe zi (sau la cerere, cu force = true). */
    suspend fun refresh(force: Boolean): Result<Boolean> = safeCall {
        val today = LocalDate.now().toString()
        if (!force && prefs.getString(KEY_LAST_SYNC, null) == today) return@safeCall false
        val workouts = remote.getRandomWorkouts(WORKOUTS_PER_DAY)
        dao.replaceAll(workouts.map { it.toEntity() })
        prefs.edit { putString(KEY_LAST_SYNC, today) }
        true
    }

    suspend fun quoteOfTheDay(): Quote = safeCall { remote.getQuoteOfTheDay() }
        .getOrDefault(ApiWorkoutDataSource.DEFAULT_QUOTE)

    suspend fun setCompleted(workout: Workout, completed: Boolean) = dao.setCompleted(workout.id, completed)

    suspend fun delete(workout: Workout) = dao.delete(workout.toEntity())

    private companion object {
        const val KEY_LAST_SYNC = "last_workout_sync_date"
        const val WORKOUTS_PER_DAY = 4
    }
}
