package com.example.shopapp.ui.checkout

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.shopapp.data.repo.CartRepository
import org.junit.After
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented UI behavior tests for CheckoutScreen — PRD R5 (check out):
 * field-level validation messages and successful order placement.
 */
class CheckoutScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun reset() = CartRepository.clear()

    @After
    fun tearDown() = CartRepository.clear()

    @Test
    fun placeOrder_withBlankFields_showsValidationErrors_andDoesNotNavigate() {
        var placedOrder: String? = null
        composeRule.setContent { CheckoutScreen(onOrderPlaced = { placedOrder = it }) }

        composeRule.onNodeWithText("Place order").performClick()

        composeRule.onNodeWithText("Name is required").assertIsDisplayed()
        composeRule.onNodeWithText("Address is required").assertIsDisplayed()
        assertNull(placedOrder)
    }

    @Test
    fun typingName_clearsItsError() {
        composeRule.setContent { CheckoutScreen(onOrderPlaced = {}) }
        composeRule.onNodeWithText("Place order").performClick()
        composeRule.onNodeWithText("Name is required").assertIsDisplayed()

        composeRule.onNodeWithText("Full name").performTextInput("Ada")

        composeRule.onNodeWithText("Name is required").assertDoesNotExist()
    }

    @Test
    fun placeOrder_withValidFields_emitsOrderNumber() {
        var placedOrder: String? = null
        composeRule.setContent { CheckoutScreen(onOrderPlaced = { placedOrder = it }) }

        composeRule.onNodeWithText("Full name").performTextInput("Ada Lovelace")
        composeRule.onNodeWithText("Shipping address").performTextInput("221B Baker Street")
        composeRule.onNodeWithText("Place order").performClick()

        composeRule.runOnIdle {
            assertTrue(
                "order number was $placedOrder",
                placedOrder?.matches(Regex("ORD-\\d{6}")) == true,
            )
        }
    }
}
