package com.example.shopapp.ui.checkout

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented UI behavior tests for ConfirmationScreen — PRD R6 (order confirmation):
 * displays the order reference and a path back to shopping.
 */
class ConfirmationScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun showsOrderReferenceAndConfirmation() {
        composeRule.setContent { ConfirmationScreen(orderNumber = "ORD-123456", onContinue = {}) }

        composeRule.onNodeWithText("✅ Order placed!").assertIsDisplayed()
        composeRule.onNodeWithText("Order ORD-123456").assertIsDisplayed()
    }

    @Test
    fun continueShopping_invokesCallback() {
        var continued = false
        composeRule.setContent { ConfirmationScreen(orderNumber = "ORD-123456", onContinue = { continued = true }) }

        composeRule.onNodeWithText("Continue shopping").performClick()

        assertTrue(continued)
    }
}
