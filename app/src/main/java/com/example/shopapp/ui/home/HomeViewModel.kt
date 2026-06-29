package com.example.shopapp.ui.home

import androidx.lifecycle.ViewModel
import com.example.shopapp.data.model.Product
import com.example.shopapp.data.repo.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class HomeViewModel : ViewModel() {
    private val _products = MutableStateFlow(ProductRepository.products)
    val products: StateFlow<List<Product>> = _products.asStateFlow()
}
