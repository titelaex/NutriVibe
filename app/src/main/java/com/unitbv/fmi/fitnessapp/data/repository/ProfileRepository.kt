package com.unitbv.fmi.fitnessapp.data.repository

import com.unitbv.fmi.fitnessapp.data.local.dao.ProfileDao
import com.unitbv.fmi.fitnessapp.data.local.entity.toEntity
import com.unitbv.fmi.fitnessapp.data.local.entity.toModel
import com.unitbv.fmi.fitnessapp.data.remote.ProfileRemoteDataSource
import com.unitbv.fmi.fitnessapp.logic.FitnessCalculator
import com.unitbv.fmi.fitnessapp.models.UserStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * Offline-first: UI-ul observa DOAR Room (observeProfile). refresh() aduce profilul de la
 * server si il scrie in Room, iar Flow-ul din DAO anunta automat UI-ul.
 */
class ProfileRepository(
    private val dao: ProfileDao,
    private val remote: ProfileRemoteDataSource,
    private val auth: AuthRepository
) {
    private fun userId() = auth.currentUserId ?: throw NotAuthenticatedException()

    fun observeProfile(): Flow<UserStats?> {
        val uid = auth.currentUserId ?: return flowOf(null)
        return dao.observe(uid).map { it?.toModel() }
    }

    /** Aduce profilul de pe server in Room. Success(true) = utilizatorul are profil. */
    suspend fun refresh(): Result<Boolean> = safeCall {
        val uid = userId()
        val profile = remote.getProfile(uid)
        if (profile != null) dao.upsert(profile.toEntity(uid))
        profile != null
    }

    /**
     * Decide daca utilizatorul trebuie trimis la onboarding.
     * Daca serverul nu raspunde dar avem profil local, il folosim pe cel local.
     */
    suspend fun hasProfile(): Result<Boolean> {
        val uid = auth.currentUserId ?: return Result.success(false)
        if (dao.get(uid) != null) return Result.success(true)
        return refresh()
    }

    /** Recalculeaza macro-urile si salveaza: intai local (sigur), apoi pe server (poate esua). */
    suspend fun saveProfile(stats: UserStats): SyncStatus {
        val uid = userId()
        val computed = FitnessCalculator.calculateMacros(stats)
        dao.upsert(computed.toEntity(uid))
        return pushToServer(uid, computed)
    }

    /** Salveaza fara recalculare (ex. actualizarea streak-ului). */
    suspend fun updateProfile(stats: UserStats): SyncStatus {
        val uid = userId()
        dao.upsert(stats.toEntity(uid))
        return pushToServer(uid, stats)
    }

    private suspend fun pushToServer(uid: String, stats: UserStats): SyncStatus =
        safeCall { remote.saveProfile(uid, stats) }
            .fold(onSuccess = { SyncStatus.SYNCED }, onFailure = { SyncStatus.LOCAL_ONLY })

    suspend fun clearLocal() = dao.clear()
}
