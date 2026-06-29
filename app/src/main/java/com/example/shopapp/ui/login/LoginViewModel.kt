package com.example.shopapp.ui.login

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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
        _uiState.update { it.copy(email = value, emailError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null) }
    }

    /** Returns true if validation passes (any well-formed credentials are accepted). */
    fun submit(): Boolean {
        var passed = false
        _uiState.update { state ->
            val emailError = when {
                state.email.isBlank() -> "Email is required"
                !state.email.contains("@") || !state.email.contains(".") -> "Enter a valid email"
                else -> null
            }
            val passwordError = if (state.password.isBlank()) "Password is required" else null
            passed = emailError == null && passwordError == null
            state.copy(emailError = emailError, passwordError = passwordError)
        }
        return passed
    }
}
