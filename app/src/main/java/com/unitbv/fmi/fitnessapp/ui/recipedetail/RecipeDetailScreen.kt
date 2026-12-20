package com.unitbv.fmi.fitnessapp.ui.recipedetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unitbv.fmi.fitnessapp.models.Recipe
import com.unitbv.fmi.fitnessapp.ui.common.EmptyState
import com.unitbv.fmi.fitnessapp.ui.common.LoadingState
import com.unitbv.fmi.fitnessapp.ui.common.ObserveAsEvents
import com.unitbv.fmi.fitnessapp.ui.recipes.CaloriesBadge
import com.unitbv.fmi.fitnessapp.ui.recipes.MacroBar
import com.unitbv.fmi.fitnessapp.ui.recipes.RecipeFormDialog

@Composable
fun RecipeDetailRoute(
    onBack: () -> Unit,
    viewModel: RecipeDetailViewModel = viewModel(factory = RecipeDetailViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            RecipeDetailEvent.NavigateBack -> onBack()
            is RecipeDetailEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
        }
    }
    RecipeDetailScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onAddToJournal = viewModel::onAddToJournal,
        onEdit = viewModel::onEditClick,
        onDelete = viewModel::onDeleteClick
    )
    state.form?.let { RecipeFormDialog(it, viewModel::onFormChange, viewModel::onDismissForm, viewModel::onSaveForm) }
    if (state.showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissDelete,
            title = { Text("Ștergi rețeta?") },
            text = { Text("Rețeta „${state.recipe?.name.orEmpty()}” va fi ștearsă definitiv.") },
            confirmButton = { TextButton(onClick = viewModel::onConfirmDelete) { Text("Șterge", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = viewModel::onDismissDelete) { Text("Anulează") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    state: RecipeDetailUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onAddToJournal: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Detalii rețetă") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Înapoi") }
                },
                actions = {
                    // doar retetele proprii pot fi editate (cele implicite se pot doar sterge local)
                    if (state.recipe?.isOwn == true) {
                        IconButton(onClick = onEdit) { Icon(Icons.Rounded.Edit, contentDescription = "Editează") }
                    }
                    if (state.recipe != null) {
                        IconButton(onClick = onDelete) { Icon(Icons.Rounded.Delete, contentDescription = "Șterge") }
                    }
                }
            )
        }
    ) { padding ->
        val recipe = state.recipe
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))
            recipe == null -> EmptyState(
                icon = Icons.Rounded.SearchOff,
                title = "Rețeta nu mai există",
                message = "Este posibil să fi fost ștearsă.",
                actionLabel = "Înapoi",
                onAction = onBack,
                modifier = Modifier.padding(padding)
            )
            else -> RecipeContent(recipe, onAddToJournal, Modifier.padding(padding))
        }
    }
}

@Composable
private fun RecipeContent(recipe: Recipe, onAddToJournal: () -> Unit, modifier: Modifier) {
    Box(modifier.fillMaxSize().verticalScroll(rememberScrollState()), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 720.dp).fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(recipe.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.AccessTime, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                Text("${recipe.prepTime} min • ${recipe.category} • ${recipe.difficulty}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                CaloriesBadge(recipe.calories)
            }
            MacroBar(recipe)
            if (recipe.ingredients.isNotEmpty()) {
                Text("Ingrediente", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                recipe.ingredients.forEach { Text("• $it", color = MaterialTheme.colorScheme.onSurface) }
            }
            if (recipe.instructions.isNotBlank()) {
                Text("Mod de preparare", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text(recipe.instructions, color = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = onAddToJournal, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Adaugă în jurnalul de azi")
            }
        }
    }
}
