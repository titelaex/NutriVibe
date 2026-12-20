package com.unitbv.fmi.fitnessapp.ui.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unitbv.fmi.fitnessapp.ui.common.EmptyState
import com.unitbv.fmi.fitnessapp.ui.common.LoadingState
import com.unitbv.fmi.fitnessapp.ui.common.ObserveAsEvents

@Composable
fun RecipesRoute(
    onRecipeClick: (String) -> Unit,
    viewModel: RecipesViewModel = viewModel(factory = RecipesViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is RecipesEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
        }
    }
    RecipesScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onCategorySelected = viewModel::onCategorySelected,
        onRefresh = viewModel::refresh,
        onAddClick = viewModel::onAddClick,
        onRecipeClick = onRecipeClick
    )
    state.form?.let { form ->
        RecipeFormDialog(form, viewModel::onFormChange, viewModel::onDismissForm, viewModel::onSaveForm)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesScreen(
    state: RecipesUiState,
    snackbarHostState: SnackbarHostState,
    onCategorySelected: (String?) -> Unit,
    onRefresh: () -> Unit,
    onAddClick: () -> Unit,
    onRecipeClick: (String) -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) { Icon(Icons.Rounded.Add, contentDescription = "Adaugă rețetă") }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(8.dp))
                Text("Rețete sănătoase", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(selected = state.selectedCategory == null, onClick = { onCategorySelected(null) }, label = { Text("Toate") })
                }
                items(state.categories) { category ->
                    FilterChip(selected = state.selectedCategory == category, onClick = { onCategorySelected(category) }, label = { Text(category) })
                }
            }
            PullToRefreshBox(isRefreshing = state.isRefreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
                when {
                    state.isLoading -> LoadingState()
                    state.recipes.isEmpty() -> EmptyState(
                        icon = Icons.Rounded.SearchOff,
                        title = "Nicio rețetă aici",
                        message = "Nu există rețete în această categorie. Adaugă una cu butonul +.",
                        actionLabel = "Reîncarcă",
                        onAction = onRefresh
                    )
                    // Adaptive: pe telefon portret 1 coloana, in landscape / tableta 2-3 coloane
                    else -> LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 300.dp),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.recipes, key = { it.id }) { recipe ->
                            RecipeCard(recipe, onClick = { onRecipeClick(recipe.id) })
                        }
                    }
                }
            }
        }
    }
}
