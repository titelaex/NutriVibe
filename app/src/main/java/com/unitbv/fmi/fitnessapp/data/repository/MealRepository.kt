package com.unitbv.fmi.fitnessapp.data.repository

import com.unitbv.fmi.fitnessapp.data.local.dao.MealDao
import com.unitbv.fmi.fitnessapp.data.local.entity.toEntity
import com.unitbv.fmi.fitnessapp.data.local.entity.toModel
import com.unitbv.fmi.fitnessapp.data.remote.MealRemoteDataSource
import com.unitbv.fmi.fitnessapp.models.Meal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * Repository offline-first pentru jurnalul de mese.
 *  - citire: Room -> Flow -> ViewModel -> UI
 *  - scriere: Room intai (marcat synced=false), apoi server; la succes se marcheaza synced=true
 *  - refresh: trimite ce a ramas nesincronizat, apoi aduce lista de la server in Room
 */
class MealRepository(
    private val dao: MealDao,
    private val remote: MealRemoteDataSource,
    private val auth: AuthRepository
) {
    private fun userId() = auth.currentUserId ?: throw NotAuthenticatedException()

    fun observeMeals(date: LocalDate): Flow<List<Meal>> {
        val uid = auth.currentUserId ?: return flowOf(emptyList())
        return dao.observeMealsForDate(uid, date.toString()).map { list -> list.map { it.toModel() } }
    }

    suspend fun refresh(date: LocalDate): Result<Unit> = safeCall {
        val uid = userId()
        pushUnsynced(uid)
        val remoteMeals = remote.getMeals(uid, date.toString())
        dao.replaceSyncedForDate(uid, date.toString(), remoteMeals.map { it.toEntity(uid, synced = true) })
    }

    /** Adauga sau actualizeaza (upsert dupa id). */
    suspend fun saveMeal(meal: Meal): SyncStatus {
        val uid = userId()
        dao.upsert(meal.toEntity(uid, synced = false))
        return safeCall { remote.saveMeal(uid, meal) }.fold(
            onSuccess = {
                dao.upsert(meal.toEntity(uid, synced = true))
                SyncStatus.SYNCED
            },
            onFailure = { SyncStatus.LOCAL_ONLY }
        )
    }

    suspend fun deleteMeal(meal: Meal): SyncStatus {
        val uid = userId()
        dao.delete(meal.toEntity(uid, synced = true))
        return safeCall { remote.deleteMeal(uid, meal.id) }
            .fold(onSuccess = { SyncStatus.SYNCED }, onFailure = { SyncStatus.LOCAL_ONLY })
    }

    private suspend fun pushUnsynced(uid: String) {
        dao.getUnsynced(uid).forEach { entity ->
            safeCall { remote.saveMeal(uid, entity.toModel()) }
                .onSuccess { dao.upsert(entity.copy(synced = true)) }
        }
    }

    suspend fun clearLocal() = dao.clear()
}
