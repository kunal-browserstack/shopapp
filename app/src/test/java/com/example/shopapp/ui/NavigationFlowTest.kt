package com.example.shopapp.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shopapp.data.model.Product
import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.ui.cart.CartScreen
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * R8 — Reliable navigation / no dead ends.
 * Verifies checkout entry point visibility and tab bar presence.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class NavigationFlowTest {

    private val product = Product(1, "Widget", "Tools", 10.00, "desc", 0)

    @Before fun setUp() = CartRepository.clear()
    @After fun tearDown() = CartRepository.clear()

    @get:Rule
    val composeTestRule = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    @Test
    fun emptyCart_checkoutButtonAbsent() {
        composeTestRule.setContent {
            CartScreen(onCheckout = {})
        }
        composeTestRule.onNodeWithText("Checkout").assertDoesNotExist()
    }

    @Test
    fun cartWithItems_checkoutButtonPresent() {
        CartRepository.add(product)
        composeTestRule.setContent {
            CartScreen(onCheckout = {})
        }
        composeTestRule.onNodeWithText("Checkout").assertIsDisplayed()
    }

    @Test
    fun shopApp_tabBar_showsHomeTab() {
        composeTestRule.setContent {
            com.example.shopapp.ShopApp()
        }
        composeTestRule.onNodeWithText("Home").assertIsDisplayed()
    }

    @Test
    fun shopApp_tabBar_showsSearchTab() {
        composeTestRule.setContent {
            com.example.shopapp.ShopApp()
        }
        composeTestRule.onNodeWithText("Search").assertIsDisplayed()
    }

    @Test
    fun shopApp_tabBar_showsCartTab() {
        composeTestRule.setContent {
            com.example.shopapp.ShopApp()
        }
        composeTestRule.onNodeWithText("Cart").assertIsDisplayed()
    }
}
