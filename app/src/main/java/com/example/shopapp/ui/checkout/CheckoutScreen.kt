package com.example.shopapp.ui.checkout

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CheckoutScreen(
    onOrderPlaced: (String) -> Unit,
    viewModel: CheckoutViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Checkout", modifier = Modifier.padding(bottom = 16.dp))
        OutlinedTextField(
            value = state.name,
            onValueChange = viewModel::onNameChange,
            label = { Text("Full name") },
            isError = state.nameError != null,
            supportingText = { state.nameError?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        )
        OutlinedTextField(
            value = state.address,
            onValueChange = viewModel::onAddressChange,
            label = { Text("Shipping address") },
            isError = state.addressError != null,
            supportingText = { state.addressError?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        )
        Button(
            onClick = { viewModel.placeOrder()?.let(onOrderPlaced) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Place order")
        }
    }
}
