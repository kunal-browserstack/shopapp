package com.example.shopapp.ui.cart

import androidx.lifecycle.ViewModel
import com.example.shopapp.data.model.CartItem
import com.example.shopapp.data.repo.CartRepository
import kotlinx.coroutines.flow.StateFlow

class CartViewModel : ViewModel() {
    val items: StateFlow<List<CartItem>> = CartRepository.items

    fun increment(productId: Int, current: Int) = CartRepository.updateQuantity(productId, current + 1)
    fun decrement(productId: Int, current: Int) = CartRepository.updateQuantity(productId, current - 1)
    fun remove(productId: Int) = CartRepository.remove(productId)
}
