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

/** R4 — Manage the cart */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class CartScreenTest {

    private val product = Product(1, "Widget", "Tools", 10.00, "A handy widget", 0)

    @Before fun setUp() = CartRepository.clear()
    @After fun tearDown() = CartRepository.clear()

    @get:Rule
    val composeTestRule = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    @Test
    fun emptyCart_showsEmptyState() {
        composeTestRule.setContent {
            CartScreen(onCheckout = {})
        }
        composeTestRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
    }

    @Test
    fun withItem_showsProductName() {
        CartRepository.add(product)
        composeTestRule.setContent {
            CartScreen(onCheckout = {})
        }
        composeTestRule.onNodeWithText(product.name).assertIsDisplayed()
    }

    @Test
    fun withItem_showsQuantity() {
        CartRepository.add(product, 2)
        composeTestRule.setContent {
            CartScreen(onCheckout = {})
        }
        composeTestRule.onNodeWithText("2").assertIsDisplayed()
    }

    @Test
    fun withItem_showsCheckoutButton() {
        CartRepository.add(product)
        composeTestRule.setContent {
            CartScreen(onCheckout = {})
        }
        composeTestRule.onNodeWithText("Checkout").assertIsDisplayed()
    }

    @Test
    fun emptyCart_noCheckoutButton() {
        composeTestRule.setContent {
            CartScreen(onCheckout = {})
        }
        composeTestRule.onNodeWithText("Checkout").assertDoesNotExist()
    }

    @Test
    fun withItem_showsTotal() {
        CartRepository.add(product, 2)
        composeTestRule.setContent {
            CartScreen(onCheckout = {})
        }
        composeTestRule.onNodeWithText("$20.00", substring = true).assertIsDisplayed()
    }
}
