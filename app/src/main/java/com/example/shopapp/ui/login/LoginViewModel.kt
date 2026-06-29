package com.example.shopapp.ui.login

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
)

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(email = value, emailError = null)
    }

    fun onPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(password = value, passwordError = null)
    }

    /** Returns true if validation passes (any well-formed credentials are accepted). */
    fun submit(): Boolean {
        val state = _uiState.value
        val emailError = when {
            state.email.isBlank() -> "Email is required"
            !state.email.contains("@") || !state.email.contains(".") -> "Enter a valid email"
            else -> null
        }
        val passwordError = if (state.password.isBlank()) "Password is required" else null
        _uiState.value = state.copy(emailError = emailError, passwordError = passwordError)
        return emailError == null && passwordError == null
    }
}
