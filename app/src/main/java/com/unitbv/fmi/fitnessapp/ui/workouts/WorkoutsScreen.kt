package com.unitbv.fmi.fitnessapp.ui.workouts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unitbv.fmi.fitnessapp.models.Workout
import com.unitbv.fmi.fitnessapp.ui.common.EmptyState
import com.unitbv.fmi.fitnessapp.ui.common.LoadingState
import com.unitbv.fmi.fitnessapp.ui.common.ObserveAsEvents
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun WorkoutsRoute(viewModel: WorkoutsViewModel = viewModel(factory = WorkoutsViewModel.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is WorkoutsEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
        }
    }
    WorkoutsScreen(state, snackbarHostState, viewModel::onRefresh, viewModel::onToggleCompleted, viewModel::onDelete)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutsScreen(
    state: WorkoutsUiState,
    snackbarHostState: SnackbarHostState,
    onRefresh: () -> Unit,
    onToggleCompleted: (Workout) -> Unit,
    onDelete: (Workout) -> Unit
) {
    val dateText = remember(state.today) {
        state.today.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("ro-RO")))
    }
    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        PullToRefreshBox(isRefreshing = state.isRefreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize().padding(padding)) {
            if (state.isLoading) {
                LoadingState()
                return@PullToRefreshBox
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 320.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // header-ul ocupa toata latimea grilei
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column {
                        Text("Antrenamentul zilei", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text(
                            "Program pentru $dateText • ${state.completedCount}/${state.workouts.size} finalizate",
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text("Trage în jos pentru un antrenament nou.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                state.quote?.let { quote ->
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer), shape = RoundedCornerShape(12.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                Text("Citatul zilei", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text("„${quote.text}”", style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                Text("— ${quote.author}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.align(Alignment.End))
                            }
                        }
                    }
                }
                if (state.workouts.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyState(
                            icon = Icons.Rounded.CloudOff,
                            title = "Niciun exercițiu salvat",
                            message = "Conectează-te la internet și reîncarcă pentru a genera antrenamentul zilei.",
                            actionLabel = "Reîncarcă",
                            onAction = onRefresh
                        )
                    }
                } else {
                    items(state.workouts, key = { it.id }) { workout ->
                        WorkoutCard(workout, onToggleCompleted = { onToggleCompleted(workout) }, onDelete = { onDelete(workout) })
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutCard(workout: Workout, onToggleCompleted: () -> Unit, onDelete: () -> Unit) {
    val setsReps = workout.description.substringBefore(" | ")
    val details = workout.description.substringAfter(" | ", "")
    Card(
        onClick = onToggleCompleted,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 12.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer).padding(10.dp)) {
                Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    workout.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    textDecoration = if (workout.completed) TextDecoration.LineThrough else null
                )
                Text("$setsReps • ${workout.category} • ${workout.durationMin} min", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                if (details.isNotBlank()) {
                    Text(details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Checkbox(checked = workout.completed, onCheckedChange = { onToggleCompleted() })
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.Delete, contentDescription = "Șterge ${workout.name}", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
