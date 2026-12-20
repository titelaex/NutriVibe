package com.unitbv.fmi.fitnessapp.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unitbv.fmi.fitnessapp.models.Meal
import com.unitbv.fmi.fitnessapp.models.MealType
import com.unitbv.fmi.fitnessapp.ui.common.EmptyState
import com.unitbv.fmi.fitnessapp.ui.common.LoadingState
import com.unitbv.fmi.fitnessapp.ui.common.ObserveAsEvents
import com.unitbv.fmi.fitnessapp.ui.common.ValidatedTextField
import com.unitbv.fmi.fitnessapp.ui.theme.nutriColors
import com.unitbv.fmi.fitnessapp.ui.scanner.BarcodeScannerDialog
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun DashboardRoute(viewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is DashboardEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
            is DashboardEvent.MealDeleted -> {
                val result = snackbarHostState.showSnackbar(
                    message = "\"${event.meal.name}\" a fost ștearsă",
                    actionLabel = "Anulează",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) viewModel.onUndoDelete(event.meal)
            }
        }
    }

    DashboardScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onRefresh = viewModel::refresh,
        onDateSelected = viewModel::onDateSelected,
        onAddMeal = viewModel::onAddMealClick,
        onEditMeal = viewModel::onEditMealClick,
        onDeleteMeal = viewModel::onDeleteMeal
    )

    state.mealForm?.let { form ->
        MealDialog(
            form = form,
            onChange = viewModel::onMealFormChange,
            onDismiss = viewModel::onDismissMealForm,
            onSave = viewModel::onSaveMeal,
            onScan = viewModel::onScanClick
        )
        if (form.isScanning) {
            BarcodeScannerDialog(
                onDismiss = viewModel::onScanDismiss,
                onBarcodeScanned = viewModel::onBarcodeScanned
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    state: DashboardUiState,
    snackbarHostState: SnackbarHostState,
    onRefresh: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onAddMeal: () -> Unit,
    onEditMeal: (Meal) -> Unit,
    onDeleteMeal: (Meal) -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddMeal) {
                Icon(Icons.Rounded.Add, contentDescription = "Adaugă masă")
            }
        }
    ) { padding ->
        if (state.isLoading) {
            LoadingState(Modifier.padding(padding))
            return@Scaffold
        }
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item { Header(state, Modifier.widthIn(max = 720.dp)) }
                item { DateSelector(state.selectedDate, state.dates, onDateSelected, Modifier.widthIn(max = 720.dp)) }
                item { CaloriesCard(state, Modifier.widthIn(max = 720.dp)) }
                item {
                    Row(Modifier.widthIn(max = 720.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (state.selectedDate == LocalDate.now()) "Mesele de azi" else "Mesele din ${state.selectedDate}",
                            style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                if (state.meals.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Rounded.RestaurantMenu,
                            title = "Nicio masă adăugată",
                            message = "Apasă pe + pentru a adăuga prima masă din această zi.",
                            actionLabel = "Adaugă masă",
                            onAction = onAddMeal
                        )
                    }
                } else {
                    // key = id: Compose stie ce element s-a schimbat (animatii si performanta corecte)
                    items(state.meals, key = { it.id }) { meal ->
                        MealItem(meal, onClick = { onEditMeal(meal) }, onDelete = { onDeleteMeal(meal) }, modifier = Modifier.widthIn(max = 720.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(state: DashboardUiState, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                "Bună, ${state.profile?.firstName?.ifBlank { null } ?: "Utilizator"}!",
                style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text("Hai să urmărim progresul de azi", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val tint = if (state.isTodayGoalMet) MaterialTheme.nutriColors.success else MaterialTheme.colorScheme.onSurfaceVariant
        Surface(color = tint.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp)) {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Eco, contentDescription = "Zile consecutive", tint = tint, modifier = Modifier.size(20.dp))
                Text("${state.profile?.calorieStreak ?: 0}", color = tint, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CaloriesCard(state: DashboardUiState, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.nutriColors
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(24.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Calorii consumate", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(16.dp))
            val over = state.progress > 1f
            val track = MaterialTheme.colorScheme.surfaceVariant
            val arc = if (over) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            Box(Modifier.size(170.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(170.dp)) {
                    val stroke = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(color = track, startAngle = 270f, sweepAngle = 360f, useCenter = false, style = stroke)
                    drawArc(color = arc, startAngle = 270f, sweepAngle = state.progress.coerceAtMost(1f) * 360f, useCenter = false, style = stroke)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${state.consumedCalories}", style = MaterialTheme.typography.headlineLarge, color = if (over) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
                    Text("/ ${state.goalCalories} kcal", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MacroSummaryCard(Modifier.weight(1f), "Proteine", "${state.totalProtein}g", Icons.Rounded.FitnessCenter, colors.protein)
                MacroSummaryCard(Modifier.weight(1f), "Carbohidrați", "${state.totalCarbs}g", Icons.Rounded.Grain, colors.carbs)
                MacroSummaryCard(Modifier.weight(1f), "Grăsimi", "${state.totalFats}g", Icons.Rounded.WaterDrop, colors.fats)
            }
        }
    }
}

@Composable
fun MacroSummaryCard(modifier: Modifier, label: String, value: String, icon: ImageVector, color: Color) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(12.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(32.dp).clip(CircleShape).background(color.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun MealItem(meal: Meal, onClick: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.nutriColors
    val (icon, color) = when (meal.type) {
        MealType.BREAKFAST -> Icons.Rounded.WbSunny to colors.calories
        MealType.LUNCH -> Icons.Rounded.Restaurant to MaterialTheme.colorScheme.primary
        MealType.DINNER -> Icons.Rounded.NightsStay to MaterialTheme.colorScheme.secondary
        else -> Icons.Rounded.FavoriteBorder to colors.protein
    }
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(color.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(meal.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${meal.type} • ${meal.grams}g • P ${meal.protein}g C ${meal.carbs}g G ${meal.fats}g",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            Text("${meal.calories} kcal", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.Delete, contentDescription = "Șterge ${meal.name}", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun DateSelector(selected: LocalDate, dates: List<LocalDate>, onSelect: (LocalDate) -> Unit, modifier: Modifier = Modifier) {
    val today = LocalDate.now()
    val locale = Locale.forLanguageTag("ro-RO")
    LazyRow(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(dates, key = { it.toString() }) { date ->
            val isSelected = date == selected
            val isToday = date == today
            Card(
                onClick = { onSelect(date) },
                modifier = Modifier.width(46.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        isSelected -> MaterialTheme.colorScheme.primary
                        isToday -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                ),
                shape = RoundedCornerShape(12.dp),
                border = if (isToday && !isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
            ) {
                val content = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                Column(Modifier.padding(vertical = 8.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale).replaceFirstChar { it.titlecase(locale) }, style = MaterialTheme.typography.labelSmall, color = content)
                    Spacer(Modifier.height(4.dp))
                    Text("${date.dayOfMonth}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = content)
                }
            }
        }
    }
}

@Composable
private fun MealDialog(
    form: MealForm,
    onChange: ((MealForm) -> MealForm) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onScan: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (form.isEditing) "Editează masa" else "Adaugă masă", color = MaterialTheme.colorScheme.primary) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!form.isEditing) {
                    // Scanare cod de bare: produsul gasit precompleteaza campurile
                    OutlinedButton(
                        onClick = onScan,
                        enabled = !form.isLookingUpProduct,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (form.isLookingUpProduct) {
                            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.QrCodeScanner, contentDescription = null)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(if (form.isLookingUpProduct) "Caut produsul..." else "Scanează cod de bare")
                    }
                    form.scanError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    form.product?.let {
                        Text(
                            "Valori la 100 g: ${it.caloriesPer100g} kcal. Schimbă gramajul și se recalculează.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                ValidatedTextField(form.name, { v -> onChange { it.copy(name = v) } }, "Nume masă", form.errors["name"], Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ValidatedTextField(form.grams, { v -> onChange { it.withGrams(v) } }, "Gramaj (g)", form.errors["grams"], Modifier.weight(1f), keyboardType = KeyboardType.Number)
                    ValidatedTextField(form.calories, { v -> onChange { it.copy(calories = v) } }, "Calorii", form.errors["calories"], Modifier.weight(1f), keyboardType = KeyboardType.Number)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ValidatedTextField(form.protein, { v -> onChange { it.copy(protein = v) } }, "Prot.", form.errors["protein"], Modifier.weight(1f), keyboardType = KeyboardType.Number)
                    ValidatedTextField(form.carbs, { v -> onChange { it.copy(carbs = v) } }, "Carb.", form.errors["carbs"], Modifier.weight(1f), keyboardType = KeyboardType.Number)
                    ValidatedTextField(form.fats, { v -> onChange { it.copy(fats = v) } }, "Grăs.", form.errors["fats"], Modifier.weight(1f), keyboardType = KeyboardType.Number)
                }
                Text("Tip masă", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                MealType.all.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { type ->
                            FilterChip(
                                selected = form.type == type,
                                onClick = { onChange { it.copy(type = type) } },
                                label = { Text(type) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { Button(onClick = onSave) { Text("Salvează") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anulează") } }
    )
}
