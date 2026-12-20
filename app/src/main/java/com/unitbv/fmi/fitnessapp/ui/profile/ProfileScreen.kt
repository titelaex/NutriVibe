package com.unitbv.fmi.fitnessapp.ui.profile

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unitbv.fmi.fitnessapp.models.UserStats
import com.unitbv.fmi.fitnessapp.ui.common.EmptyState
import com.unitbv.fmi.fitnessapp.ui.common.LoadingState
import com.unitbv.fmi.fitnessapp.ui.common.ObserveAsEvents
import com.unitbv.fmi.fitnessapp.ui.common.ValidatedTextField
import com.unitbv.fmi.fitnessapp.ui.theme.nutriColors
import java.util.Locale

@Composable
fun ProfileRoute(
    onLoggedOut: () -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            ProfileEvent.LoggedOut -> onLoggedOut()
            is ProfileEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
        }
    }
    ProfileScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onEdit = viewModel::onEditClick,
        onUnitsChange = viewModel::onUnitsChange,
        onChangePassword = viewModel::onChangePassword,
        onLogout = viewModel::onLogoutClick
    )
    state.form?.let { EditProfileDialog(it, viewModel::onFormChange, viewModel::onDismissForm, viewModel::onSaveForm) }
    if (state.showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissLogout,
            title = { Text("Te deconectezi?") },
            text = { Text("Datele salvate pe acest telefon vor fi șterse. Cele sincronizate rămân în cont.") },
            confirmButton = { TextButton(onClick = viewModel::onConfirmLogout) { Text("Deconectare", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = viewModel::onDismissLogout) { Text("Anulează") } }
        )
    }
}

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    snackbarHostState: SnackbarHostState,
    onEdit: () -> Unit,
    onUnitsChange: (Boolean) -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        if (state.isLoading) {
            LoadingState(Modifier.padding(padding))
            return@Scaffold
        }
        Box(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 720.dp).fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Profilul meu", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onEdit) { Icon(Icons.Rounded.Edit, contentDescription = "Editează profilul", tint = MaterialTheme.colorScheme.primary) }
                }
                val profile = state.profile
                if (profile == null) {
                    EmptyState(
                        icon = Icons.Rounded.Analytics,
                        title = "Profil incomplet",
                        message = "Nu am găsit datele tale. Completează profilul pentru a-ți calcula obiectivele.",
                        actionLabel = "Completează profilul",
                        onAction = onEdit
                    )
                } else {
                    UserHeader(profile, state.email)
                    SectionTitle("Analiză corporală", Icons.Rounded.Analytics)
                    BodyStats(profile, state.useImperial)
                    SectionTitle("Obiective zilnice", Icons.Rounded.TrackChanges)
                    DailyTargets(profile)
                }
                SectionTitle("Setări", Icons.Rounded.Settings)
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    ListItem(
                        headlineContent = { Text("Unități imperiale (lbs, inch)") },
                        supportingContent = { Text(if (state.useImperial) "Imperial" else "Metric (kg, cm)") },
                        leadingContent = { Icon(Icons.Rounded.Straighten, contentDescription = null) },
                        trailingContent = { Switch(checked = state.useImperial, onCheckedChange = onUnitsChange) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                    ListItem(
                        headlineContent = { Text("Schimbă parola", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("Trimite link de resetare pe email") },
                        leadingContent = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        modifier = Modifier.padding(0.dp),
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        trailingContent = { TextButton(onClick = onChangePassword) { Text("Trimite") } }
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Deconectare")
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun UserHeader(profile: UserStats, email: String?) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(20.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            val initials = "${profile.firstName.firstOrNull() ?: 'U'}${profile.lastName.firstOrNull() ?: ""}".uppercase()
            Box(Modifier.size(64.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                Text(initials, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text("${profile.firstName} ${profile.lastName}".trim().ifBlank { "Utilizator" }, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                email?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                if (profile.calorieStreak > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Eco, contentDescription = null, tint = MaterialTheme.nutriColors.success, modifier = Modifier.size(16.dp))
                        Text(
                            " ${profile.calorieStreak} ${if (profile.calorieStreak == 1) "zi" else "zile"} la rând",
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.nutriColors.success, fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BodyStats(profile: UserStats, imperial: Boolean) {
    val c = MaterialTheme.nutriColors
    val weight = if (imperial) String.format(Locale.US, "%.1f lbs", profile.weight * 2.20462f) else String.format(Locale.US, "%.1f kg", profile.weight)
    val height = if (imperial) String.format(Locale.US, "%.1f in", profile.height * 0.393701f) else String.format(Locale.US, "%.0f cm", profile.height)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InfoCard(Modifier.weight(1f), "Greutate", weight, Icons.Rounded.MonitorWeight, c.calories)
        InfoCard(Modifier.weight(1f), "Înălțime", height, Icons.Rounded.Height, c.carbs)
        InfoCard(Modifier.weight(1f), "BMI", String.format(Locale.US, "%.1f", profile.bmi), Icons.Rounded.Speed, c.protein)
    }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), shape = RoundedCornerShape(16.dp)) {
        ProfileListItem("Obiectiv", profile.goal, Icons.Rounded.Flag)
        HorizontalDivider(Modifier.padding(horizontal = 16.dp))
        ProfileListItem("Tip corporal", profile.bodyType, Icons.Rounded.Accessibility)
        HorizontalDivider(Modifier.padding(horizontal = 16.dp))
        ProfileListItem("Activitate", profile.activityLevel, Icons.AutoMirrored.Rounded.DirectionsRun)
    }
}

@Composable
private fun DailyTargets(profile: UserStats) {
    val c = MaterialTheme.nutriColors
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TargetCard(Modifier.weight(1f), "Calorii", "${profile.dailyCalories} kcal", Icons.Rounded.LocalFireDepartment, c.calories)
        TargetCard(Modifier.weight(1f), "Proteine", "${profile.proteinGrams}g", Icons.Rounded.FitnessCenter, c.protein)
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TargetCard(Modifier.weight(1f), "Carbohidrați", "${profile.carbGrams}g", Icons.Rounded.Grain, c.carbs)
        TargetCard(Modifier.weight(1f), "Grăsimi", "${profile.fatGrams}g", Icons.Rounded.WaterDrop, c.fats)
    }
}

@Composable
private fun ProfileListItem(title: String, value: String, icon: ImageVector) {
    ListItem(
        headlineContent = { Text(title, fontWeight = FontWeight.Bold) },
        supportingContent = { Text(value.ifBlank { "Nespecificat" }) },
        leadingContent = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
}

@Composable
private fun InfoCard(modifier: Modifier, label: String, value: String, icon: ImageVector, color: Color) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(12.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(color.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}

@Composable
private fun TargetCard(modifier: Modifier, label: String, value: String, icon: ImageVector, color: Color) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(color.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun EditProfileDialog(form: ProfileForm, onChange: ((ProfileForm) -> ProfileForm) -> Unit, onDismiss: () -> Unit, onSave: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editează profilul", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ValidatedTextField(form.firstName, { v -> onChange { it.copy(firstName = v) } }, "Prenume", form.errors["firstName"], Modifier.fillMaxWidth())
                ValidatedTextField(form.lastName, { v -> onChange { it.copy(lastName = v) } }, "Nume", form.errors["lastName"], Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ValidatedTextField(form.age, { v -> onChange { it.copy(age = v) } }, "Vârstă", form.errors["age"], Modifier.weight(1f), keyboardType = KeyboardType.Number)
                    ValidatedTextField(form.height, { v -> onChange { it.copy(height = v) } }, "Înălțime", form.errors["height"], Modifier.weight(1f), keyboardType = KeyboardType.Decimal)
                    ValidatedTextField(form.weight, { v -> onChange { it.copy(weight = v) } }, "Greutate", form.errors["weight"], Modifier.weight(1f), keyboardType = KeyboardType.Decimal)
                }
                ChipGroup("Gen", listOf("Feminin", "Masculin"), form.gender) { v -> onChange { it.copy(gender = v) } }
                ChipGroup("Activitate", listOf("Sedentar", "Ușor activ", "Moderat", "Foarte activ"), form.activityLevel) { v -> onChange { it.copy(activityLevel = v) } }
                ChipGroup("Obiectiv", listOf("Slăbire", "Menținere", "Creștere masă"), form.goal) { v -> onChange { it.copy(goal = v) } }
                ChipGroup("Tip corporal", listOf("Ectomorf", "Mezomorf", "Endomorf"), form.bodyType) { v -> onChange { it.copy(bodyType = v) } }
            }
        },
        confirmButton = { Button(onClick = onSave) { Text("Salvează") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anulează") } }
    )
}

@Composable
private fun ChipGroup(title: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    options.chunked(2).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { option ->
                FilterChip(selected = selected == option, onClick = { onSelect(option) }, label = { Text(option, maxLines = 1) }, modifier = Modifier.weight(1f))
            }
        }
    }
}
