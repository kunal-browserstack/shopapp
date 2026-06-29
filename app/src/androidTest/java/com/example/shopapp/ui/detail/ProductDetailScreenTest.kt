package com.example.shopapp.ui.detail

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.shopapp.data.repo.CartRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented UI behavior tests for ProductDetailScreen — PRD R2 (view product detail):
 * details rendering, quantity stepper (floors at 1), and add-to-cart confirmation.
 */
class ProductDetailScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun reset() = CartRepository.clear()

    @After
    fun tearDown() = CartRepository.clear()

    @Test
    fun showsProductDetails() {
        composeRule.setContent { ProductDetailScreen(productId = 1) }

        composeRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeRule.onNodeWithText("$129.99").assertIsDisplayed()
        composeRule.onNodeWithText(
            "Over-ear wireless headphones with active noise cancelling.",
        ).assertIsDisplayed()
    }

    @Test
    fun unknownProduct_showsNotFound() {
        composeRule.setContent { ProductDetailScreen(productId = 9999) }

        composeRule.onNodeWithText("Product not found").assertIsDisplayed()
    }

    @Test
    fun incrementAndDecrement_updateQuantity_andFloorAtOne() {
        composeRule.setContent { ProductDetailScreen(productId = 1) }

        composeRule.onNodeWithText("1").assertIsDisplayed()
        composeRule.onNodeWithText("+").performClick()
        composeRule.onNodeWithText("2").assertIsDisplayed()

        // Decrement back to 1, then once more — must not drop below 1.
        composeRule.onNodeWithText("-").performClick()
        composeRule.onNodeWithText("-").performClick()
        composeRule.onNodeWithText("1").assertIsDisplayed()
    }

    @Test
    fun addToCart_addsSelectedQuantity_andShowsConfirmation() {
        composeRule.setContent { ProductDetailScreen(productId = 1) }
        composeRule.onNodeWithText("+").performClick() // quantity 2

        composeRule.onNodeWithText("Add to cart").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Added to cart").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Added to cart").assertIsDisplayed()

        val item = CartRepository.items.value.single()
        assertEquals(1, item.product.id)
        assertEquals(2, item.quantity)
    }
}
