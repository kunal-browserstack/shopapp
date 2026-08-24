package com.example.shopapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shopapp.data.repo.CartRepository
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** End-to-end journeys over the real app on a real device (PRD §5: browse → cart → checkout → confirmation). */
@RunWith(AndroidJUnit4::class)
class EndToEndTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before fun setUp() = CartRepository.clear()
    @After fun tearDown() = CartRepository.clear()

    @Test
    fun fullPurchaseJourney_browseToConfirmation() {
        // Browse → product detail
        composeRule.onNodeWithText("Aurora Headphones").performClick()
        composeRule.onNodeWithText("$129.99").assertIsDisplayed()

        // Quantity 2, add to cart, snackbar confirms
        composeRule.onNodeWithText("+").performClick()
        composeRule.onNodeWithText("Add to cart").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Added to cart").fetchSemanticsNodes().isNotEmpty()
        }

        // Back to grid, open cart
        Espresso.pressBack()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Cart").performClick()
        composeRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeRule.onNodeWithText("2").assertIsDisplayed()
        composeRule.onNodeWithText("Total: $259.98").assertIsDisplayed()

        // Checkout: validation blocks empty submit
        composeRule.onNodeWithText("Checkout").performClick()
        composeRule.onNodeWithText("Place order").performClick()
        composeRule.onNodeWithText("Name is required").assertIsDisplayed()

        // Fill form, place order
        composeRule.onNodeWithText("Full name").performTextInput("Ada Lovelace")
        composeRule.onNodeWithText("Shipping address").performTextInput("1 Analytical St, London")
        composeRule.onNodeWithText("Place order").performClick()

        // Confirmation with order reference
        composeRule.onNodeWithText("✅ Order placed!").assertIsDisplayed()
        composeRule.onNodeWithText("Order ORD-", substring = true).assertIsDisplayed()

        // Continue shopping: back at catalog, cart emptied
        composeRule.onNodeWithText("Continue shopping").performClick()
        composeRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeRule.onNodeWithText("Cart").performClick()
        composeRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
    }

    @Test
    fun rapidNavigationStress_appStaysResponsive() {
        repeat(10) {
            composeRule.onNodeWithText("Search").performClick()
            composeRule.onNodeWithText("Cart").performClick()
            composeRule.onNodeWithText("Home").performClick()
            composeRule.onNodeWithText("Aurora Headphones").performClick()
            composeRule.onNodeWithText("Add to cart").assertIsDisplayed()
            Espresso.pressBack()
            composeRule.waitForIdle()
        }
        composeRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
    }
}
