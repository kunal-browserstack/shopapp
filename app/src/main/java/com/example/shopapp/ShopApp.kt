package com.example.shopapp

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.shopapp.ui.detail.ProductDetailScreen
import com.example.shopapp.ui.cart.CartScreen
import com.example.shopapp.ui.checkout.CheckoutScreen
import com.example.shopapp.ui.checkout.ConfirmationScreen
import com.example.shopapp.ui.home.HomeScreen
import com.example.shopapp.ui.login.LoginScreen
import com.example.shopapp.ui.search.SearchScreen
import com.example.shopapp.navigation.BottomNavItem
import com.example.shopapp.navigation.CartKey
import com.example.shopapp.navigation.CheckoutKey
import com.example.shopapp.navigation.ConfirmationKey
import com.example.shopapp.navigation.HomeKey
import com.example.shopapp.navigation.ProductDetailKey
import com.example.shopapp.navigation.SearchKey
import com.example.shopapp.navigation.TopLevelBackStack

@Composable
fun ShopApp() {
    var isLoggedIn by rememberSaveable { mutableStateOf(false) }
    if (!isLoggedIn) {
        LoginScreen(onLoginSuccess = { isLoggedIn = true })
    } else {
        MainScaffold()
    }
}

@Composable
private fun MainScaffold() {
    val topLevelBackStack = remember { TopLevelBackStack<NavKey>(HomeKey) }
    val topLevelKeys = BottomNavItem.entries.map { it.key }
    val currentKey = topLevelBackStack.backStack.lastOrNull()
    val showBottomBar = currentKey in topLevelKeys

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    BottomNavItem.entries.forEach { item ->
                        NavigationBarItem(
                            selected = topLevelBackStack.topLevelKey == item.key,
                            onClick = { topLevelBackStack.addTopLevel(item.key) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavDisplay(
            backStack = topLevelBackStack.backStack,
            onBack = { topLevelBackStack.removeLast() },
            modifier = Modifier.padding(innerPadding),
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entry<HomeKey> {
                    HomeScreen(onProductClick = { id -> topLevelBackStack.add(ProductDetailKey(id)) })
                }
                entry<SearchKey> {
                    SearchScreen(onProductClick = { id -> topLevelBackStack.add(ProductDetailKey(id)) })
                }
                entry<CartKey> {
                    CartScreen(onCheckout = { topLevelBackStack.add(CheckoutKey) })
                }
                entry<ProductDetailKey> { key -> ProductDetailScreen(productId = key.productId) }
                entry<CheckoutKey> {
                    CheckoutScreen(onOrderPlaced = { order -> topLevelBackStack.add(ConfirmationKey(order)) })
                }
                entry<ConfirmationKey> { key ->
                    ConfirmationScreen(
                        orderNumber = key.orderNumber,
                        onContinue = { topLevelBackStack.resetTo(HomeKey) },
                    )
                }
            },
        )
    }
}
