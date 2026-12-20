package com.unitbv.fmi.fitnessapp.ui.login

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.unitbv.fmi.fitnessapp.data.repository.AuthRepository
import com.unitbv.fmi.fitnessapp.data.repository.ProfileRepository
import com.unitbv.fmi.fitnessapp.logic.Validators
import com.unitbv.fmi.fitnessapp.ui.common.appContainer
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Starea ecranului de login: imutabila (data class cu val), modificata doar prin copy(). */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isRegisterMode: Boolean = false,
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val isCheckingSession: Boolean = true,
    val errorMessage: String? = null
)

/** Evenimente one-shot: se consuma o singura data (nu fac parte din stare). */
sealed interface LoginEvent {
    data object NavigateToDashboard : LoginEvent
    data object NavigateToOnboarding : LoginEvent
    data class ShowMessage(val message: String) : LoginEvent
}

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // MutableStateFlow e privat; UI-ul primeste doar StateFlow (read-only) -> UDF
    private val _uiState = MutableStateFlow(
        LoginUiState(email = savedStateHandle[KEY_EMAIL] ?: "")
    )
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _events = Channel<LoginEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        checkExistingSession()
    }

    // ---- evenimente venite din UI ----

    fun onEmailChange(value: String) {
        savedStateHandle[KEY_EMAIL] = value // supravietuieste si mortii procesului
        _uiState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onPasswordChange(value: String) =
        _uiState.update { it.copy(password = value, passwordError = null, errorMessage = null) }

    fun onTogglePasswordVisibility() =
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }

    fun onToggleMode() = _uiState.update {
        it.copy(isRegisterMode = !it.isRegisterMode, errorMessage = null, emailError = null, passwordError = null)
    }

    fun onSubmit() {
        val state = _uiState.value
        val emailError = Validators.email(state.email)
        val passwordError = Validators.password(state.password)
        if (emailError != null || passwordError != null) {
            _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            if (state.isRegisterMode) register(state.email, state.password) else signIn(state.email, state.password)
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun onForgotPassword() {
        val emailError = Validators.email(_uiState.value.email)
        if (emailError != null) {
            _uiState.update { it.copy(emailError = "Introdu un email valid pentru resetarea parolei.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.sendPasswordReset(_uiState.value.email)
                .onSuccess { _events.send(LoginEvent.ShowMessage("Email-ul de resetare a fost trimis! Verifică inbox-ul.")) }
                .onFailure { e -> _uiState.update { it.copy(errorMessage = e.message) } }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    // ---- logica ----

    private fun checkExistingSession() {
        if (authRepository.currentUserId == null) {
            _uiState.update { it.copy(isCheckingSession = false) }
            return
        }
        viewModelScope.launch { routeAfterAuthentication() }
    }

    private suspend fun signIn(email: String, password: String) {
        authRepository.signIn(email, password)
            .onSuccess { routeAfterAuthentication() }
            .onFailure { e -> _uiState.update { it.copy(errorMessage = e.message) } }
    }

    /** Contul se creeaza AICI, apoi navigam la onboarding fara sa transmitem parola. */
    private suspend fun register(email: String, password: String) {
        authRepository.register(email, password)
            .onSuccess { _events.send(LoginEvent.NavigateToOnboarding) }
            .onFailure { e -> _uiState.update { it.copy(errorMessage = e.message) } }
    }

    private suspend fun routeAfterAuthentication() {
        val hasProfile = profileRepository.hasProfile()
        _uiState.update { it.copy(isCheckingSession = false) }
        hasProfile
            .onSuccess { exists ->
                _events.send(if (exists) LoginEvent.NavigateToDashboard else LoginEvent.NavigateToOnboarding)
            }
            .onFailure {
                // fara retea si fara profil local: nu stim daca are profil -> mergem la Dashboard
                // (mai bine un Dashboard gol decat sa refaca onboarding-ul)
                _events.send(LoginEvent.ShowMessage("Nu am putut verifica profilul (offline)."))
                _events.send(LoginEvent.NavigateToDashboard)
            }
    }

    companion object {
        private const val KEY_EMAIL = "email"

        val Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                LoginViewModel(container.authRepository, container.profileRepository, createSavedStateHandle())
            }
        }
    }
}
