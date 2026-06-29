package com.example.shopapp.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey

enum class BottomNavItem(val key: NavKey, val label: String, val icon: ImageVector) {
    HOME(HomeKey, "Home", Icons.Filled.Home),
    SEARCH(SearchKey, "Search", Icons.Filled.Search),
    CART(CartKey, "Cart", Icons.Filled.ShoppingCart),
}
