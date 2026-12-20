package com.unitbv.fmi.fitnessapp.ui.recipedetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.unitbv.fmi.fitnessapp.data.repository.MealRepository
import com.unitbv.fmi.fitnessapp.data.repository.RecipeRepository
import com.unitbv.fmi.fitnessapp.data.repository.SyncStatus
import com.unitbv.fmi.fitnessapp.data.repository.safeCall
import com.unitbv.fmi.fitnessapp.models.Meal
import com.unitbv.fmi.fitnessapp.models.MealType
import com.unitbv.fmi.fitnessapp.models.Recipe
import com.unitbv.fmi.fitnessapp.models.RecipeCategory
import com.unitbv.fmi.fitnessapp.navigation.RecipeDetail
import com.unitbv.fmi.fitnessapp.ui.common.appContainer
import com.unitbv.fmi.fitnessapp.ui.recipes.RecipeForm
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

data class RecipeDetailUiState(
    val isLoading: Boolean = true,
    val recipe: Recipe? = null,
    val form: RecipeForm? = null,
    val showDeleteConfirm: Boolean = false
)

sealed interface RecipeDetailEvent {
    data class ShowMessage(val message: String) : RecipeDetailEvent
    data object NavigateBack : RecipeDetailEvent
}

class RecipeDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val recipeRepository: RecipeRepository,
    private val mealRepository: MealRepository
) : ViewModel() {

    /**
     * Argumentul type-safe: Navigation pune ruta RecipeDetail(recipeId) in SavedStateHandle,
     * iar toRoute<RecipeDetail>() o reconstruieste. Supravietuieste si rotirii si mortii procesului.
     */
    private val recipeId: String = savedStateHandle.toRoute<RecipeDetail>().recipeId

    private val form = MutableStateFlow<RecipeForm?>(null)
    private val showDeleteConfirm = MutableStateFlow(false)

    val uiState: StateFlow<RecipeDetailUiState> = combine(
        recipeRepository.observeRecipe(recipeId), form, showDeleteConfirm
    ) { recipe, form, confirm ->
        RecipeDetailUiState(isLoading = false, recipe = recipe, form = form, showDeleteConfirm = confirm)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipeDetailUiState())

    private val _events = Channel<RecipeDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    /** Adauga reteta in jurnalul de azi ca masa (legatura Retete -> Dashboard). */
    fun onAddToJournal() {
        val recipe = uiState.value.recipe ?: return
        viewModelScope.launch {
            val meal = Meal(
                id = UUID.randomUUID().toString(),
                name = recipe.name,
                calories = recipe.calories,
                protein = recipe.protein,
                carbs = recipe.carbs,
                fats = recipe.fats,
                type = when (recipe.category) {
                    RecipeCategory.BREAKFAST -> MealType.BREAKFAST
                    RecipeCategory.DINNER -> MealType.DINNER
                    RecipeCategory.SNACKS -> MealType.SNACK
                    else -> MealType.LUNCH
                },
                date = LocalDate.now().toString(),
                timestamp = System.currentTimeMillis()
            )
            safeCall { mealRepository.saveMeal(meal) }
                .onSuccess { status ->
                    _events.send(RecipeDetailEvent.ShowMessage(
                        if (status == SyncStatus.SYNCED) "Adăugată în jurnalul de azi." else "Adăugată local (offline)."
                    ))
                }
                .onFailure { _events.send(RecipeDetailEvent.ShowMessage("Nu am putut adăuga masa.")) }
        }
    }

    fun onEditClick() { uiState.value.recipe?.let { form.value = RecipeForm.from(it) } }
    fun onDismissForm() { form.value = null }
    fun onFormChange(transform: (RecipeForm) -> RecipeForm) =
        form.update { current -> current?.let { transform(it).copy(errors = emptyMap()) } }

    fun onSaveForm() {
        val current = form.value ?: return
        val errors = current.validate()
        if (errors.isNotEmpty()) {
            form.value = current.copy(errors = errors)
            return
        }
        form.value = null
        viewModelScope.launch {
            safeCall { recipeRepository.saveRecipe(current.toRecipe()) }
                .onFailure { _events.send(RecipeDetailEvent.ShowMessage("Nu am putut salva modificările.")) }
        }
    }

    fun onDeleteClick() { showDeleteConfirm.value = true }
    fun onDismissDelete() { showDeleteConfirm.value = false }

    fun onConfirmDelete() {
        val recipe = uiState.value.recipe ?: return
        showDeleteConfirm.value = false
        viewModelScope.launch {
            safeCall { recipeRepository.deleteRecipe(recipe) }
                .onSuccess { _events.send(RecipeDetailEvent.NavigateBack) }
                .onFailure { _events.send(RecipeDetailEvent.ShowMessage("Nu am putut șterge rețeta.")) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val c = appContainer()
                RecipeDetailViewModel(createSavedStateHandle(), c.recipeRepository, c.mealRepository)
            }
        }
    }
}
