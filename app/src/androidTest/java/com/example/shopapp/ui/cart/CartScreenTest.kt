package com.example.shopapp.ui.cart

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.shopapp.data.model.Product
import com.example.shopapp.data.repo.CartRepository
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Instrumented UI behavior test for [CartScreen]. Covers PRD R4 (manage the cart). */
class CartScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val headphones = Product(1, "Aurora Headphones", "Audio", 100.0, "desc", 0)

    @Before
    fun setUp() = CartRepository.clear()

    @Test
    fun emptyCart_showsEmptyState() {
        composeTestRule.setContent { CartScreen(onCheckout = {}) }
        composeTestRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
    }

    @Test
    fun cart_showsItemsAndRunningTotal() {
        CartRepository.add(headphones, 2)
        composeTestRule.setContent { CartScreen(onCheckout = {}) }
        composeTestRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeTestRule.onNodeWithText("Total: $200.00").assertIsDisplayed()
    }

    @Test
    fun increment_updatesQuantityAndTotal() {
        CartRepository.add(headphones, 1)
        composeTestRule.setContent { CartScreen(onCheckout = {}) }
        composeTestRule.onNodeWithText("+").performClick()
        composeTestRule.onNodeWithText("2").assertIsDisplayed()
        composeTestRule.onNodeWithText("Total: $200.00").assertIsDisplayed()
    }

    @Test
    fun decrementToZero_removesItem_showingEmptyState() {
        CartRepository.add(headphones, 1)
        composeTestRule.setContent { CartScreen(onCheckout = {}) }
        composeTestRule.onNodeWithText("-").performClick()
        composeTestRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
    }

    @Test
    fun remove_clearsItem() {
        CartRepository.add(headphones, 1)
        composeTestRule.setContent { CartScreen(onCheckout = {}) }
        composeTestRule.onNodeWithText("Remove").performClick()
        composeTestRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
    }

    @Test
    fun checkoutButton_invokesCallback() {
        CartRepository.add(headphones, 1)
        var checkoutClicked = false
        composeTestRule.setContent { CartScreen(onCheckout = { checkoutClicked = true }) }
        composeTestRule.onNodeWithText("Checkout").performClick()
        assertTrue(checkoutClicked)
    }
}
