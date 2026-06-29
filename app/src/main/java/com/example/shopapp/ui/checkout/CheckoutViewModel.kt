package com.example.shopapp.ui.checkout

import androidx.lifecycle.ViewModel
import com.example.shopapp.data.repo.CartRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

data class CheckoutUiState(
    val name: String = "",
    val address: String = "",
    val nameError: String? = null,
    val addressError: String? = null,
    val orderNumber: String? = null,
)

class CheckoutViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, nameError = null) }
    }

    fun onAddressChange(value: String) {
        _uiState.update { it.copy(address = value, addressError = null) }
    }

    /** Validates fields. On success clears the cart, sets an order number, returns it (or null on failure). */
    fun placeOrder(): String? {
        val state = _uiState.value
        val nameError = if (state.name.isBlank()) "Name is required" else null
        val addressError = if (state.address.isBlank()) "Address is required" else null
        if (nameError != null || addressError != null) {
            _uiState.value = state.copy(nameError = nameError, addressError = addressError)
            return null
        }
        val orderNumber = "ORD-" + (100000 + Random.nextInt(900000))
        CartRepository.clear()
        _uiState.value = state.copy(orderNumber = orderNumber)
        return orderNumber
    }
}
