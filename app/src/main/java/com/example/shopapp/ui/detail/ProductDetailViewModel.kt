package com.example.shopapp.ui.detail

import androidx.lifecycle.ViewModel
import com.example.shopapp.data.model.Product
import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.data.repo.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProductDetailViewModel(productId: Int) : ViewModel() {

    val product: Product? = ProductRepository.getById(productId)

    private val _quantity = MutableStateFlow(1)
    val quantity: StateFlow<Int> = _quantity.asStateFlow()

    fun increment() { _quantity.value += 1 }
    fun decrement() { if (_quantity.value > 1) _quantity.value -= 1 }

    fun addToCart() {
        product?.let { CartRepository.add(it, _quantity.value) }
    }
}
