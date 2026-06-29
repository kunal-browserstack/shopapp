package com.example.shopapp.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shopapp.ui.checkout.ConfirmationScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** R6 — Order confirmation */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class ConfirmationScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    @Test
    fun showsOrderPlacedMessage() {
        composeTestRule.setContent {
            ConfirmationScreen(orderNumber = "ORD-123456", onContinue = {})
        }
        composeTestRule.onNodeWithText("Order placed!", substring = true).assertIsDisplayed()
    }

    @Test
    fun showsOrderNumber() {
        composeTestRule.setContent {
            ConfirmationScreen(orderNumber = "ORD-123456", onContinue = {})
        }
        composeTestRule.onNodeWithText("ORD-123456", substring = true).assertIsDisplayed()
    }

    @Test
    fun continueShopping_button_firesCallback() {
        var callbackFired = false
        composeTestRule.setContent {
            ConfirmationScreen(orderNumber = "ORD-123456", onContinue = { callbackFired = true })
        }
        composeTestRule.onNodeWithText("Continue shopping").performClick()
        composeTestRule.waitForIdle()
        assert(callbackFired) { "onContinue callback was not invoked" }
    }
}
