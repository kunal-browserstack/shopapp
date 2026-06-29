package com.example.shopapp.ui.cart

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.data.repo.ProductRepository
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented UI behavior tests for CartScreen — PRD R4 (manage the cart):
 * empty state, quantity controls, remove, running total, and checkout entry.
 */
class CartScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val product = ProductRepository.getById(1)!! // Aurora Headphones, $129.99

    @Before
    fun reset() = CartRepository.clear()

    @After
    fun tearDown() = CartRepository.clear()

    @Test
    fun emptyCart_showsEmptyState() {
        composeRule.setContent { CartScreen(onCheckout = {}) }

        composeRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
    }

    @Test
    fun showsItemNameAndRunningTotal() {
        CartRepository.add(product, 1)
        composeRule.setContent { CartScreen(onCheckout = {}) }

        composeRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeRule.onNodeWithText("Total: $129.99").assertIsDisplayed()
    }

    @Test
    fun increment_raisesQuantityAndTotal() {
        CartRepository.add(product, 1)
        composeRule.setContent { CartScreen(onCheckout = {}) }

        composeRule.onNodeWithText("+").performClick()

        composeRule.onNodeWithText("2").assertIsDisplayed()
        composeRule.onNodeWithText("Total: $259.98").assertIsDisplayed()
    }

    @Test
    fun decrementFromOne_removesItem_revealingEmptyState() {
        CartRepository.add(product, 1)
        composeRule.setContent { CartScreen(onCheckout = {}) }

        composeRule.onNodeWithText("-").performClick()

        composeRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
    }

    @Test
    fun remove_clearsTheLine() {
        CartRepository.add(product, 3)
        composeRule.setContent { CartScreen(onCheckout = {}) }

        composeRule.onNodeWithText("Remove").performClick()

        composeRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
    }

    @Test
    fun checkoutButton_invokesCallback() {
        CartRepository.add(product, 1)
        var checkoutClicked = false
        composeRule.setContent { CartScreen(onCheckout = { checkoutClicked = true }) }

        composeRule.onNodeWithText("Checkout").performClick()

        assertTrue(checkoutClicked)
    }
}
