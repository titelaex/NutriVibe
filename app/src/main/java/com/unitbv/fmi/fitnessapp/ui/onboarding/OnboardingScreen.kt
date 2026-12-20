package com.unitbv.fmi.fitnessapp.ui.onboarding

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unitbv.fmi.fitnessapp.ui.common.ObserveAsEvents
import com.unitbv.fmi.fitnessapp.ui.common.ValidatedTextField

@Composable
fun OnboardingRoute(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = viewModel(factory = OnboardingViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            OnboardingEvent.Finished -> onFinished()
            is OnboardingEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
        }
    }

    OnboardingScreen(state, snackbarHostState, viewModel)
}

@Composable
private fun OnboardingScreen(
    state: OnboardingUiState,
    snackbarHostState: SnackbarHostState,
    actions: OnboardingViewModel
) {
    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Personalizează experiența", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text("Completează datele pentru planul tău personalizat", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                LinearProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                )
                Text(
                    "Pasul ${state.step} din ${OnboardingUiState.TOTAL_STEPS}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.End).padding(top = 4.dp)
                )
                Spacer(Modifier.height(16.dp))

                when (state.step) {
                    1 -> BiometricsStep(state, actions)
                    2 -> SectionCard("B. Stil de viață", Icons.AutoMirrored.Rounded.DirectionsRun) {
                        RadioGroup(
                            options = listOf(
                                "Sedentar" to "Muncă de birou, fără sport",
                                "Ușor activ" to "1-3 antrenamente/săptămână",
                                "Moderat" to "3-5 antrenamente/săptămână",
                                "Foarte activ" to "Sport zilnic"
                            ),
                            selected = state.activityLevel,
                            onSelect = actions::onActivityLevelChange
                        )
                    }
                    3 -> GoalStep(state, actions)
                    else -> SectionCard("D. Evaluare corp", Icons.Rounded.Accessibility) {
                        RadioGroup(
                            options = listOf(
                                "Ectomorf" to "Subțire, greu de pus masă",
                                "Mezomorf" to "Atletic, pune masă ușor",
                                "Endomorf" to "Structură robustă, stochează grăsime ușor"
                            ),
                            selected = state.bodyType,
                            onSelect = actions::onBodyTypeChange
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (state.step > 1) {
                        OutlinedButton(
                            onClick = actions::onBack,
                            enabled = !state.isSaving,
                            modifier = Modifier.weight(1f).height(56.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Înapoi")
                        }
                    }
                    Button(
                        onClick = actions::onNext,
                        enabled = !state.isSaving,
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        when {
                            state.isSaving -> CircularProgressIndicator(Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                            state.step == OnboardingUiState.TOTAL_STEPS -> {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Creează planul")
                            }
                            else -> {
                                Text("Următor")
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BiometricsStep(state: OnboardingUiState, actions: OnboardingViewModel) {
    fun err(f: OnboardingField) = state.errors[f.name]
    SectionCard("A. Date biometrice", Icons.Rounded.Straighten) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ValidatedTextField(state.firstName, { actions.onFieldChange(OnboardingField.FIRST_NAME, it) }, "Prenume", err(OnboardingField.FIRST_NAME), Modifier.weight(1f))
            ValidatedTextField(state.lastName, { actions.onFieldChange(OnboardingField.LAST_NAME, it) }, "Nume", err(OnboardingField.LAST_NAME), Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            GenderOption("Bărbat", Icons.Rounded.Male, state.gender == "Masculin", Modifier.weight(1f)) { actions.onGenderChange("Masculin") }
            GenderOption("Femeie", Icons.Rounded.Female, state.gender == "Feminin", Modifier.weight(1f)) { actions.onGenderChange("Feminin") }
        }
        Spacer(Modifier.height(8.dp))
        ValidatedTextField(state.age, { actions.onFieldChange(OnboardingField.AGE, it) }, "Vârsta (ani)", err(OnboardingField.AGE), Modifier.fillMaxWidth(), keyboardType = KeyboardType.Number)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ValidatedTextField(state.height, { actions.onFieldChange(OnboardingField.HEIGHT, it) }, "Înălțime (cm)", err(OnboardingField.HEIGHT), Modifier.weight(1f), keyboardType = KeyboardType.Decimal)
            ValidatedTextField(state.weight, { actions.onFieldChange(OnboardingField.WEIGHT, it) }, "Greutate (kg)", err(OnboardingField.WEIGHT), Modifier.weight(1f), keyboardType = KeyboardType.Decimal)
        }
    }
}

@Composable
private fun GoalStep(state: OnboardingUiState, actions: OnboardingViewModel) {
    SectionCard("C. Obiective", Icons.Rounded.Flag) {
        RadioGroup(
            options = listOf("Slăbire" to "Deficit caloric", "Menținere" to "Păstrezi greutatea actuală", "Creștere masă" to "Surplus caloric"),
            selected = state.goal,
            onSelect = actions::onGoalChange
        )
        if (state.goal != "Menținere") {
            Spacer(Modifier.height(16.dp))
            ValidatedTextField(
                state.targetWeight, { actions.onFieldChange(OnboardingField.TARGET_WEIGHT, it) },
                "Greutate dorită (kg)", state.errors[OnboardingField.TARGET_WEIGHT.name],
                Modifier.fillMaxWidth(), keyboardType = KeyboardType.Decimal
            )
            Text("În cât timp? (aprox. ${state.targetWeeks.toInt()} săptămâni)", color = MaterialTheme.colorScheme.onSurface)
            Slider(value = state.targetWeeks, onValueChange = actions::onTargetWeeksChange, valueRange = 4f..52f, steps = 47)
        }
    }
}

@Composable
private fun GenderOption(label: String, icon: ImageVector, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val content = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        modifier = modifier.selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Icon(icon, contentDescription = null, tint = content)
            Spacer(Modifier.width(8.dp))
            Text(label, color = content, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun RadioGroup(options: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
        Column(Modifier.padding(vertical = 8.dp)) {
            options.forEach { (value, description) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                        .selectable(selected = selected == value, onClick = { onSelect(value) }, role = Role.RadioButton)
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    RadioButton(selected = selected == value, onClick = null)
                    Column(Modifier.padding(start = 8.dp)) {
                        Text(value, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun SectionCard(title: String, icon: ImageVector, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                Spacer(Modifier.width(12.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}
