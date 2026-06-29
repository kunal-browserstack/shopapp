package com.example.shopapp.data.model

import androidx.annotation.DrawableRes

data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val price: Double,
    val description: String,
    @DrawableRes val imageRes: Int,
)
