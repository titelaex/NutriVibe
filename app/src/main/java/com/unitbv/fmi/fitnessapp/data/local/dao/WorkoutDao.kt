package com.unitbv.fmi.fitnessapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.unitbv.fmi.fitnessapp.data.local.entity.WorkoutEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    @Query("SELECT * FROM workouts ORDER BY name ASC")
    fun observeAll(): Flow<List<WorkoutEntity>>

    @Upsert
    suspend fun upsertAll(workouts: List<WorkoutEntity>)

    @Query("UPDATE workouts SET completed = :completed WHERE id = :id")
    suspend fun setCompleted(id: String, completed: Boolean)

    @Delete
    suspend fun delete(workout: WorkoutEntity)

    @Query("DELETE FROM workouts")
    suspend fun clear()

    @Transaction
    suspend fun replaceAll(workouts: List<WorkoutEntity>) {
        clear()
        upsertAll(workouts)
    }
}
