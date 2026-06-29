package com.example.shopapp.data.repo

import com.example.shopapp.data.model.CartItem
import com.example.shopapp.data.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object CartRepository {

    private val _items = MutableStateFlow<List<CartItem>>(emptyList())
    val items: StateFlow<List<CartItem>> = _items.asStateFlow()

    fun add(product: Product, quantity: Int = 1) {
        if (quantity <= 0) return
        val current = _items.value
        val existing = current.firstOrNull { it.product.id == product.id }
        _items.value = if (existing == null) {
            current + CartItem(product, quantity)
        } else {
            current.map {
                if (it.product.id == product.id) it.copy(quantity = it.quantity + quantity) else it
            }
        }
    }

    fun updateQuantity(productId: Int, quantity: Int) {
        val current = _items.value
        _items.value = if (quantity <= 0) {
            current.filterNot { it.product.id == productId }
        } else {
            current.map {
                if (it.product.id == productId) it.copy(quantity = quantity) else it
            }
        }
    }

    fun remove(productId: Int) {
        val current = _items.value
        _items.value = current.filterNot { it.product.id == productId }
    }

    fun clear() {
        _items.value = emptyList()
    }
}

fun List<CartItem>.totalPrice(): Double = sumOf { it.lineTotal }
fun List<CartItem>.totalCount(): Int = sumOf { it.quantity }
