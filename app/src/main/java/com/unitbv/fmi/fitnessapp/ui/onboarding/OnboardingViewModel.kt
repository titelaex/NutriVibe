package com.unitbv.fmi.fitnessapp.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.unitbv.fmi.fitnessapp.data.repository.ProfileRepository
import com.unitbv.fmi.fitnessapp.data.repository.SyncStatus
import com.unitbv.fmi.fitnessapp.data.repository.safeCall
import com.unitbv.fmi.fitnessapp.logic.Validators
import com.unitbv.fmi.fitnessapp.models.UserStats
import com.unitbv.fmi.fitnessapp.ui.common.appContainer
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingUiState(
    val step: Int = 1,
    val firstName: String = "",
    val lastName: String = "",
    val age: String = "",
    val gender: String = "Masculin",
    val height: String = "",
    val weight: String = "",
    val activityLevel: String = "Sedentar",
    val goal: String = "Menținere",
    val targetWeight: String = "",
    val targetWeeks: Float = 4f,
    val bodyType: String = "Ectomorf",
    /** cheie = numele campului, valoare = mesajul de eroare */
    val errors: Map<String, String> = emptyMap(),
    val isSaving: Boolean = false
) {
    val progress: Float get() = step / TOTAL_STEPS.toFloat()

    companion object { const val TOTAL_STEPS = 4 }
}

sealed interface OnboardingEvent {
    data object Finished : OnboardingEvent
    data class ShowMessage(val message: String) : OnboardingEvent
}

/** Campurile formularului, ca evenimentele din UI sa fie tipizate (nu string-uri libere). */
enum class OnboardingField { FIRST_NAME, LAST_NAME, AGE, HEIGHT, WEIGHT, TARGET_WEIGHT }

class OnboardingViewModel(private val profileRepository: ProfileRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    private val _events = Channel<OnboardingEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onFieldChange(field: OnboardingField, value: String) = _uiState.update {
        val withValue = when (field) {
            OnboardingField.FIRST_NAME -> it.copy(firstName = value)
            OnboardingField.LAST_NAME -> it.copy(lastName = value)
            OnboardingField.AGE -> it.copy(age = value)
            OnboardingField.HEIGHT -> it.copy(height = value)
            OnboardingField.WEIGHT -> it.copy(weight = value)
            OnboardingField.TARGET_WEIGHT -> it.copy(targetWeight = value)
        }
        withValue.copy(errors = it.errors - field.name)
    }

    fun onGenderChange(value: String) = _uiState.update { it.copy(gender = value) }
    fun onActivityLevelChange(value: String) = _uiState.update { it.copy(activityLevel = value) }
    fun onGoalChange(value: String) = _uiState.update { it.copy(goal = value, errors = it.errors - OnboardingField.TARGET_WEIGHT.name) }
    fun onTargetWeeksChange(value: Float) = _uiState.update { it.copy(targetWeeks = value) }
    fun onBodyTypeChange(value: String) = _uiState.update { it.copy(bodyType = value) }

    fun onBack() = _uiState.update { it.copy(step = (it.step - 1).coerceAtLeast(1), errors = emptyMap()) }

    fun onNext() {
        val state = _uiState.value
        val errors = validateStep(state)
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors) }
            return
        }
        if (state.step < OnboardingUiState.TOTAL_STEPS) {
            _uiState.update { it.copy(step = it.step + 1, errors = emptyMap()) }
        } else {
            save(state)
        }
    }

    private fun validateStep(s: OnboardingUiState): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        fun check(field: OnboardingField, error: String?) { if (error != null) errors[field.name] = error }
        when (s.step) {
            1 -> {
                check(OnboardingField.FIRST_NAME, Validators.required(s.firstName, "Prenumele"))
                check(OnboardingField.LAST_NAME, Validators.required(s.lastName, "Numele"))
                check(OnboardingField.AGE, Validators.intInRange(s.age, 10..120, "Vârsta"))
                check(OnboardingField.HEIGHT, Validators.floatInRange(s.height, 100f..250f, "Înălțimea"))
                check(OnboardingField.WEIGHT, Validators.floatInRange(s.weight, 30f..300f, "Greutatea"))
            }
            3 -> if (s.goal != "Menținere") {
                val rangeError = Validators.floatInRange(s.targetWeight, 30f..300f, "Greutatea dorită")
                val current = Validators.parseFloat(s.weight) ?: 0f
                val target = Validators.parseFloat(s.targetWeight)
                val error = rangeError ?: when {
                    target == null -> null
                    s.goal == "Slăbire" && target >= current -> "Trebuie să fie mai mică decât greutatea actuală ($current kg)."
                    s.goal == "Creștere masă" && target <= current -> "Trebuie să fie mai mare decât greutatea actuală ($current kg)."
                    else -> null
                }
                check(OnboardingField.TARGET_WEIGHT, error)
            }
        }
        return errors
    }

    private fun save(s: OnboardingUiState) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val stats = UserStats(
                firstName = s.firstName.trim(),
                lastName = s.lastName.trim(),
                age = s.age.trim().toIntOrNull() ?: 0,
                gender = s.gender,
                height = Validators.parseFloat(s.height) ?: 0f,
                weight = Validators.parseFloat(s.weight) ?: 0f,
                activityLevel = s.activityLevel,
                goal = s.goal,
                bodyType = s.bodyType
            )
            safeCall { profileRepository.saveProfile(stats) }
                .onSuccess { status ->
                    if (status == SyncStatus.LOCAL_ONLY) {
                        _events.send(OnboardingEvent.ShowMessage("Profil salvat pe telefon. Se va sincroniza când revii online."))
                    }
                    _events.send(OnboardingEvent.Finished)
                }
                .onFailure { e -> _events.send(OnboardingEvent.ShowMessage(e.message ?: "Nu am putut salva profilul.")) }
            _uiState.update { it.copy(isSaving = false) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { OnboardingViewModel(appContainer().profileRepository) }
        }
    }
}
