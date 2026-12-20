package com.unitbv.fmi.fitnessapp.data.repository

import com.unitbv.fmi.fitnessapp.data.local.dao.RecipeDao
import com.unitbv.fmi.fitnessapp.data.local.entity.toEntity
import com.unitbv.fmi.fitnessapp.data.local.entity.toModel
import com.unitbv.fmi.fitnessapp.data.remote.RecipeRemoteDataSource
import com.unitbv.fmi.fitnessapp.models.Recipe
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RecipeRepository(
    private val dao: RecipeDao,
    private val remote: RecipeRemoteDataSource,
    private val auth: AuthRepository
) {
    /** null = toate categoriile */
    fun observeRecipes(category: String?): Flow<List<Recipe>> =
        (if (category == null) dao.observeAll() else dao.observeByCategory(category))
            .map { list -> list.map { it.toModel() } }

    fun observeRecipe(id: String): Flow<Recipe?> = dao.observeById(id).map { it?.toModel() }

    /** Prima pornire: punem retetele implicite ca aplicatia sa aiba continut si offline. */
    suspend fun seedIfEmpty() {
        if (dao.count() == 0) dao.insertAll(DefaultRecipes.list.map { it.toEntity() })
    }

    suspend fun refresh(): Result<Int> = safeCall {
        val uid = auth.currentUserId
        val recipes = remote.getRecipes().map { (recipe, authorId) ->
            recipe.copy(isOwn = uid != null && authorId == uid)
        }
        dao.upsertAll(recipes.map { it.toEntity() })
        recipes.size
    }

    suspend fun saveRecipe(recipe: Recipe): SyncStatus {
        val uid = auth.currentUserId ?: throw NotAuthenticatedException()
        val own = recipe.copy(isOwn = true)
        dao.upsert(own.toEntity())
        return safeCall { remote.saveRecipe(uid, own) }
            .fold(onSuccess = { SyncStatus.SYNCED }, onFailure = { SyncStatus.LOCAL_ONLY })
    }

    suspend fun deleteRecipe(recipe: Recipe): SyncStatus {
        dao.delete(recipe.toEntity())
        if (!recipe.isOwn) return SyncStatus.SYNCED // retetele implicite exista doar local
        return safeCall { remote.deleteRecipe(recipe.id) }
            .fold(onSuccess = { SyncStatus.SYNCED }, onFailure = { SyncStatus.LOCAL_ONLY })
    }
}
