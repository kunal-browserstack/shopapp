package com.example.shopapp.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object HomeKey : NavKey
@Serializable data object SearchKey : NavKey
@Serializable data object CartKey : NavKey
@Serializable data class ProductDetailKey(val productId: Int) : NavKey
@Serializable data object CheckoutKey : NavKey
@Serializable data class ConfirmationKey(val orderNumber: String) : NavKey
