package com.unitbv.fmi.fitnessapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import com.unitbv.fmi.fitnessapp.data.local.entity.MealEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO = interfata prin care accesam tabela. Room genereaza implementarea la compilare (KSP).
 * Functiile care intorc Flow sunt REACTIVE: Room re-emite lista automat de fiecare data cand
 * tabela "meals" se modifica, deci UI-ul se actualizeaza singur.
 * Functiile suspend ruleaza pe un thread de fundal (Room le muta singur de pe main thread).
 */
@Dao
interface MealDao {

    @Query("SELECT * FROM meals WHERE user_id = :userId AND date = :date ORDER BY timestamp ASC")
    fun observeMealsForDate(userId: String, date: String): Flow<List<MealEntity>>

    @Query("SELECT * FROM meals WHERE id = :id")
    suspend fun getById(id: String): MealEntity?

    @Query("SELECT * FROM meals WHERE user_id = :userId AND synced = 0")
    suspend fun getUnsynced(userId: String): List<MealEntity>

    /** Insert sau update dupa cheia primara. */
    @Upsert
    suspend fun upsert(meal: MealEntity)

    @Upsert
    suspend fun upsertAll(meals: List<MealEntity>)

    @Update
    suspend fun update(meal: MealEntity)

    @Delete
    suspend fun delete(meal: MealEntity)

    @Query("DELETE FROM meals WHERE user_id = :userId AND date = :date AND synced = 1")
    suspend fun deleteSyncedForDate(userId: String, date: String)

    @Query("DELETE FROM meals")
    suspend fun clear()

    /**
     * Inlocuieste mesele sincronizate dintr-o zi cu cele venite de la server.
     * @Transaction = cele doua operatii se executa atomic (ori ambele, ori niciuna),
     * deci Flow-ul nu emite niciodata o stare intermediara cu lista goala.
     */
    @Transaction
    suspend fun replaceSyncedForDate(userId: String, date: String, meals: List<MealEntity>) {
        deleteSyncedForDate(userId, date)
        upsertAll(meals)
    }
}
