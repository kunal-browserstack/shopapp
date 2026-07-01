package com.example.shopapp.ui.checkout

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Instrumented UI behavior test for [ConfirmationScreen]. Covers PRD R6 (order confirmation). */
class ConfirmationScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun showsOrderReference() {
        composeTestRule.setContent {
            ConfirmationScreen(orderNumber = "ORD-123456", onContinue = {})
        }
        composeTestRule.onNodeWithText("✅ Order placed!").assertIsDisplayed()
        composeTestRule.onNodeWithText("Order ORD-123456").assertIsDisplayed()
    }

    @Test
    fun continueButton_invokesCallback() {
        var continued = false
        composeTestRule.setContent {
            ConfirmationScreen(orderNumber = "ORD-123456", onContinue = { continued = true })
        }
        composeTestRule.onNodeWithText("Continue shopping").performClick()
        assertTrue(continued)
    }
}
