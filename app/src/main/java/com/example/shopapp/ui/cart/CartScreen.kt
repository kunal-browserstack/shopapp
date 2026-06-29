package com.example.shopapp.ui.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shopapp.data.repo.totalPrice

@Composable
fun CartScreen(
    onCheckout: () -> Unit,
    viewModel: CartViewModel = viewModel(),
) {
    val items by viewModel.items.collectAsStateWithLifecycle()

    if (items.isEmpty()) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Text("Your cart is empty")
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(items, key = { it.product.id }) { item ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(item.product.name, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = { viewModel.decrement(item.product.id, item.quantity) }) { Text("-") }
                    Text("${item.quantity}")
                    OutlinedButton(onClick = { viewModel.increment(item.product.id, item.quantity) }) { Text("+") }
                    TextButton(onClick = { viewModel.remove(item.product.id) }) { Text("Remove") }
                }
            }
        }
        Text("Total: $${"%.2f".format(items.totalPrice())}", modifier = Modifier.padding(vertical = 12.dp))
        Button(onClick = onCheckout, modifier = Modifier.fillMaxWidth()) { Text("Checkout") }
    }
}
