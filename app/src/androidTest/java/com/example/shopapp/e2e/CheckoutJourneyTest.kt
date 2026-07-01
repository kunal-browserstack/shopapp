package com.example.shopapp.e2e

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso
import com.example.shopapp.ShopApp
import com.example.shopapp.data.repo.CartRepository
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * End-to-end journey over the full [ShopApp] — the core PRD funnel (R1→R6, R8):
 * browse → detail → add to cart → cart → checkout → confirmation → continue shopping.
 * This is the ~5% high-level "release candidate" coverage called for by the skill.
 */
class CheckoutJourneyTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun setUp() {
        CartRepository.clear()
        composeTestRule.setContent { ShopApp() }
    }

    @Test
    fun browseToConfirmation_completesFunnel_andEmptiesCart() {
        // R1: browse → open a product.
        composeTestRule.onNodeWithText("Aurora Headphones").performClick()

        // R2: bump quantity to 2 and add to cart.
        composeTestRule.onNodeWithText("+").performClick()
        composeTestRule.onNodeWithText("Add to cart").performClick()
        composeTestRule.waitUntil(timeoutMillis = 3_000) {
            composeTestRule.onAllNodesWithText("Added to cart").fetchSemanticsNodes().isNotEmpty()
        }

        // Back to home, then open the Cart tab. (R4)
        Espresso.pressBack()
        composeTestRule.onNodeWithText("Cart").performClick()
        composeTestRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeTestRule.onNodeWithText("2").assertIsDisplayed()

        // R5: checkout with minimal fields.
        composeTestRule.onNodeWithText("Checkout").performClick()
        composeTestRule.onNodeWithText("Full name").performTextInput("Ada Lovelace")
        composeTestRule.onNodeWithText("Shipping address").performTextInput("1 Infinite Loop")
        composeTestRule.onNodeWithText("Place order").performClick()

        // R6: confirmation with an order reference.
        composeTestRule.onNodeWithText("✅ Order placed!").assertIsDisplayed()

        // Continue shopping → back at home, and the cart is emptied.
        composeTestRule.onNodeWithText("Continue shopping").performClick()
        composeTestRule.onNodeWithText("Cart").performClick()
        composeTestRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
    }
}
