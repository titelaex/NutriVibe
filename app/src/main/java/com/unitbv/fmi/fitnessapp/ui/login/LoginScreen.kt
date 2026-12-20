package com.unitbv.fmi.fitnessapp.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unitbv.fmi.fitnessapp.ui.common.LoadingState
import com.unitbv.fmi.fitnessapp.ui.common.ObserveAsEvents
import com.unitbv.fmi.fitnessapp.ui.common.ValidatedTextField
import com.unitbv.fmi.fitnessapp.ui.theme.UnitBvFMI2026Theme

/**
 * "Route" = legatura cu ViewModel-ul si navigarea. Primeste doar lambda-uri de navigare,
 * deci ViewModel-ul nu cunoaste NavController-ul.
 */
@Composable
fun LoginRoute(
    onNavigateToDashboard: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    viewModel: LoginViewModel = viewModel(factory = LoginViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            LoginEvent.NavigateToDashboard -> onNavigateToDashboard()
            LoginEvent.NavigateToOnboarding -> onNavigateToOnboarding()
            is LoginEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
        }
    }

    LoginScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
        onSubmit = viewModel::onSubmit,
        onForgotPassword = viewModel::onForgotPassword,
        onToggleMode = viewModel::onToggleMode
    )
}

/** Ecran PASIV: primeste starea si trimite evenimente in sus. Usor de previzualizat. */
@Composable
fun LoginScreen(
    state: LoginUiState,
    snackbarHostState: SnackbarHostState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
    onForgotPassword: () -> Unit,
    onToggleMode: () -> Unit
) {
    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        if (state.isCheckingSession) {
            LoadingState(Modifier.padding(padding))
            return@Scaffold
        }
        Box(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                // widthIn: pe tableta / landscape formularul nu se intinde pe tot ecranul
                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(24.dp))
                Icon(Icons.Rounded.Eco, contentDescription = null, modifier = Modifier.size(72.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(12.dp))
                Text("NutriVibe", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.headlineLarge)
                Text("Alimentația ta inteligentă", color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(32.dp))

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            if (state.isRegisterMode) "Creare cont" else "Autentificare",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        state.errorMessage?.let { message ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(message, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                            }
                        }
                        ValidatedTextField(
                            value = state.email,
                            onValueChange = onEmailChange,
                            label = "Email",
                            error = state.emailError,
                            keyboardType = KeyboardType.Email,
                            enabled = !state.isLoading,
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        ValidatedTextField(
                            value = state.password,
                            onValueChange = onPasswordChange,
                            label = "Parolă",
                            error = state.passwordError,
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                            enabled = !state.isLoading,
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            visualTransformation = if (state.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = onTogglePasswordVisibility) {
                                    Icon(
                                        if (state.isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = if (state.isPasswordVisible) "Ascunde parola" else "Arată parola"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (!state.isRegisterMode) {
                            TextButton(onClick = onForgotPassword, enabled = !state.isLoading, modifier = Modifier.align(Alignment.End)) {
                                Text("Ai uitat parola?", fontWeight = FontWeight.Bold)
                            }
                        }
                        Button(
                            onClick = onSubmit,
                            enabled = !state.isLoading,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(56.dp)
                        ) {
                            if (state.isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            } else {
                                Text(if (state.isRegisterMode) "Creează cont" else "Conectare", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                TextButton(onClick = onToggleMode, enabled = !state.isLoading) {
                    Text(if (state.isRegisterMode) "Ai deja un cont? Conectează-te" else "Nu ai cont? Înregistrează-te")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    UnitBvFMI2026Theme {
        LoginScreen(
            state = LoginUiState(isCheckingSession = false, emailError = "Adresa de email nu este validă."),
            snackbarHostState = remember { SnackbarHostState() },
            onEmailChange = {}, onPasswordChange = {}, onTogglePasswordVisibility = {},
            onSubmit = {}, onForgotPassword = {}, onToggleMode = {}
        )
    }
}
