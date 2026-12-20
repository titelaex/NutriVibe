package com.unitbv.fmi.fitnessapp.ui.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.unitbv.fmi.fitnessapp.data.repository.RecipeRepository
import com.unitbv.fmi.fitnessapp.data.repository.SyncStatus
import com.unitbv.fmi.fitnessapp.data.repository.safeCall
import com.unitbv.fmi.fitnessapp.logic.Validators
import com.unitbv.fmi.fitnessapp.models.Recipe
import com.unitbv.fmi.fitnessapp.models.RecipeCategory
import com.unitbv.fmi.fitnessapp.ui.common.appContainer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/** Formular comun pentru adaugare si editare reteta (folosit si din ecranul de detaliu). */
data class RecipeForm(
    val editingId: String? = null,
    val name: String = "",
    val category: String = RecipeCategory.LUNCH,
    val calories: String = "",
    val protein: String = "",
    val carbs: String = "",
    val fats: String = "",
    val prepTime: String = "15",
    val ingredients: String = "",
    val instructions: String = "",
    val errors: Map<String, String> = emptyMap()
) {
    fun validate(): Map<String, String> = buildMap {
        Validators.required(name, "Numele rețetei")?.let { put("name", it) }
        Validators.intInRange(calories, 0..5_000, "Caloriile")?.let { put("calories", it) }
        Validators.optionalNonNegativeInt(protein, 1_000)?.let { put("protein", it) }
        Validators.optionalNonNegativeInt(carbs, 1_000)?.let { put("carbs", it) }
        Validators.optionalNonNegativeInt(fats, 1_000)?.let { put("fats", it) }
        Validators.intInRange(prepTime, 1..600, "Timpul")?.let { put("prepTime", it) }
    }

    fun toRecipe() = Recipe(
        id = editingId ?: UUID.randomUUID().toString(),
        name = name.trim(),
        category = category,
        calories = calories.trim().toIntOrNull() ?: 0,
        protein = protein.trim().toIntOrNull() ?: 0,
        carbs = carbs.trim().toIntOrNull() ?: 0,
        fats = fats.trim().toIntOrNull() ?: 0,
        prepTime = prepTime.trim().toIntOrNull() ?: 15,
        ingredients = ingredients.lines().map { it.trim() }.filter { it.isNotEmpty() },
        instructions = instructions.trim(),
        isOwn = true
    )

    companion object {
        fun from(recipe: Recipe) = RecipeForm(
            editingId = recipe.id, name = recipe.name, category = recipe.category,
            calories = recipe.calories.toString(), protein = recipe.protein.toString(),
            carbs = recipe.carbs.toString(), fats = recipe.fats.toString(),
            prepTime = recipe.prepTime.toString(), ingredients = recipe.ingredients.joinToString("\n"),
            instructions = recipe.instructions
        )
    }
}

data class RecipesUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val selectedCategory: String? = null,
    val recipes: List<Recipe> = emptyList(),
    val form: RecipeForm? = null
) {
    val categories: List<String> = RecipeCategory.all
}

sealed interface RecipesEvent {
    data class ShowMessage(val message: String) : RecipesEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class RecipesViewModel(private val repository: RecipeRepository) : ViewModel() {

    private val selectedCategory = MutableStateFlow<String?>(null)
    private val isRefreshing = MutableStateFlow(false)
    private val form = MutableStateFlow<RecipeForm?>(null)

    val uiState: StateFlow<RecipesUiState> = combine(
        selectedCategory,
        selectedCategory.flatMapLatest { repository.observeRecipes(it) },
        isRefreshing,
        form
    ) { category, recipes, refreshing, form ->
        RecipesUiState(isLoading = false, isRefreshing = refreshing, selectedCategory = category, recipes = recipes, form = form)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipesUiState())

    private val _events = Channel<RecipesEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            safeCall { repository.seedIfEmpty() }
            refresh()
        }
    }

    fun onCategorySelected(category: String?) { selectedCategory.value = category }

    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            repository.refresh()
                .onFailure { _events.send(RecipesEvent.ShowMessage("Nu s-au putut încărca rețetele online. Afișăm rețetele salvate.")) }
            isRefreshing.value = false
        }
    }

    fun onAddClick() { form.value = RecipeForm() }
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
            safeCall { repository.saveRecipe(current.toRecipe()) }
                .onSuccess { status ->
                    _events.send(RecipesEvent.ShowMessage(
                        if (status == SyncStatus.SYNCED) "Rețetă publicată!" else "Rețetă salvată pe telefon (offline)."
                    ))
                }
                .onFailure { _events.send(RecipesEvent.ShowMessage("Nu am putut salva rețeta.")) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { RecipesViewModel(appContainer().recipeRepository) }
        }
    }
}
