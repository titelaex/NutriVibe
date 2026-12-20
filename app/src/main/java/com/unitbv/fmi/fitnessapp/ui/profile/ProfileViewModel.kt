package com.unitbv.fmi.fitnessapp.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.unitbv.fmi.fitnessapp.data.repository.AuthRepository
import com.unitbv.fmi.fitnessapp.data.repository.MealRepository
import com.unitbv.fmi.fitnessapp.data.repository.ProfileRepository
import com.unitbv.fmi.fitnessapp.data.repository.SyncStatus
import com.unitbv.fmi.fitnessapp.data.repository.UserPreferencesRepository
import com.unitbv.fmi.fitnessapp.data.repository.safeCall
import com.unitbv.fmi.fitnessapp.logic.Validators
import com.unitbv.fmi.fitnessapp.models.UserStats
import com.unitbv.fmi.fitnessapp.ui.common.appContainer
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileForm(
    val firstName: String,
    val lastName: String,
    val age: String,
    val height: String,
    val weight: String,
    val gender: String,
    val activityLevel: String,
    val goal: String,
    val bodyType: String,
    val errors: Map<String, String> = emptyMap()
) {
    companion object {
        fun from(s: UserStats) = ProfileForm(
            firstName = s.firstName, lastName = s.lastName,
            age = if (s.age > 0) s.age.toString() else "",
            height = if (s.height > 0f) s.height.toString() else "",
            weight = if (s.weight > 0f) s.weight.toString() else "",
            gender = s.gender.ifBlank { "Feminin" },
            activityLevel = s.activityLevel.ifBlank { "Moderat" },
            goal = s.goal.ifBlank { "Menținere" },
            bodyType = s.bodyType.ifBlank { "Mezomorf" }
        )
    }
}

data class ProfileUiState(
    val isLoading: Boolean = true,
    val profile: UserStats? = null,
    val email: String? = null,
    val useImperial: Boolean = false,
    val form: ProfileForm? = null,
    val showLogoutConfirm: Boolean = false
)

sealed interface ProfileEvent {
    data class ShowMessage(val message: String) : ProfileEvent
    data object LoggedOut : ProfileEvent
}

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val mealRepository: MealRepository,
    private val authRepository: AuthRepository,
    private val preferences: UserPreferencesRepository
) : ViewModel() {

    private val form = MutableStateFlow<ProfileForm?>(null)
    private val showLogoutConfirm = MutableStateFlow(false)

    val uiState: StateFlow<ProfileUiState> = combine(
        profileRepository.observeProfile(), preferences.useImperial, form, showLogoutConfirm
    ) { profile, imperial, form, confirm ->
        ProfileUiState(
            isLoading = false, profile = profile, email = authRepository.currentEmail,
            useImperial = imperial, form = form, showLogoutConfirm = confirm
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    private val _events = Channel<ProfileEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch { profileRepository.refresh() }
    }

    fun onUnitsChange(imperial: Boolean) = preferences.setUseImperial(imperial)

    fun onEditClick() { form.value = ProfileForm.from(uiState.value.profile ?: UserStats()) }
    fun onDismissForm() { form.value = null }
    fun onFormChange(transform: (ProfileForm) -> ProfileForm) =
        form.update { current -> current?.let { transform(it).copy(errors = emptyMap()) } }

    fun onSaveForm() {
        val f = form.value ?: return
        val errors = buildMap {
            Validators.required(f.firstName, "Prenumele")?.let { put("firstName", it) }
            Validators.required(f.lastName, "Numele")?.let { put("lastName", it) }
            Validators.intInRange(f.age, 10..120, "Vârsta")?.let { put("age", it) }
            Validators.floatInRange(f.height, 100f..250f, "Înălțimea")?.let { put("height", it) }
            Validators.floatInRange(f.weight, 30f..300f, "Greutatea")?.let { put("weight", it) }
        }
        if (errors.isNotEmpty()) {
            form.value = f.copy(errors = errors)
            return
        }
        val base = uiState.value.profile ?: UserStats()
        val updated = base.copy(
            firstName = f.firstName.trim(), lastName = f.lastName.trim(),
            age = f.age.trim().toIntOrNull() ?: base.age,
            height = Validators.parseFloat(f.height) ?: base.height,
            weight = Validators.parseFloat(f.weight) ?: base.weight,
            gender = f.gender, activityLevel = f.activityLevel, goal = f.goal, bodyType = f.bodyType
        )
        form.value = null
        viewModelScope.launch {
            safeCall { profileRepository.saveProfile(updated) }
                .onSuccess { status ->
                    _events.send(ProfileEvent.ShowMessage(
                        if (status == SyncStatus.SYNCED) "Profil actualizat. Obiectivele au fost recalculate."
                        else "Profil salvat pe telefon (offline)."
                    ))
                }
                .onFailure { _events.send(ProfileEvent.ShowMessage("Nu am putut salva profilul.")) }
        }
    }

    fun onChangePassword() {
        val email = authRepository.currentEmail
        viewModelScope.launch {
            if (email.isNullOrBlank()) {
                _events.send(ProfileEvent.ShowMessage("Nu ești conectat cu un email valid."))
                return@launch
            }
            authRepository.sendPasswordReset(email)
                .onSuccess { _events.send(ProfileEvent.ShowMessage("Link trimis pe $email")) }
                .onFailure { e -> _events.send(ProfileEvent.ShowMessage(e.message ?: "Eroare la trimiterea email-ului.")) }
        }
    }

    fun onLogoutClick() { showLogoutConfirm.value = true }
    fun onDismissLogout() { showLogoutConfirm.value = false }

    /** Deconectare: iesim din Firebase si stergem datele personale din Room. */
    fun onConfirmLogout() {
        showLogoutConfirm.value = false
        viewModelScope.launch {
            authRepository.signOut()
            safeCall {
                mealRepository.clearLocal()
                profileRepository.clearLocal()
            }
            _events.send(ProfileEvent.LoggedOut)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val c = appContainer()
                ProfileViewModel(c.profileRepository, c.mealRepository, c.authRepository, c.userPreferences)
            }
        }
    }
}
