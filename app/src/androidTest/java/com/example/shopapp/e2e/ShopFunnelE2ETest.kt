package com.example.shopapp.e2e

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso
import com.example.shopapp.MainActivity
import com.example.shopapp.data.repo.CartRepository
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * End-to-end tests covering the big user journeys from the PRD (§5 user journey).
 * These drive the real app through [MainActivity] — full navigation, shared cart
 * singleton, and the bottom-tab back stack — rather than individual screens.
 *
 * Covers: R1 browse → R2 detail/add → R4 cart → R5 checkout → R6 confirmation,
 * plus R8 (back navigation, no dead ends) and R7-within-session (cart survives tab switches).
 */
class ShopFunnelE2ETest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun reset() = CartRepository.clear()

    @After
    fun tearDown() = CartRepository.clear()

    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitForTextSubstring(text: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun fullPurchaseJourney_fromBrowseToConfirmation_emptiesCart() {
        // R1 — browse the catalog
        waitForText("Aurora Headphones")
        composeRule.onNodeWithText("Aurora Headphones").performClick()

        // R2 — product detail, add to cart
        waitForText("Add to cart")
        composeRule.onNodeWithText("Add to cart").performClick()
        waitForText("Added to cart")

        // Detail is not a top-level tab (no bottom bar) — go back to reach the Cart tab.
        Espresso.pressBack()
        waitForText("Cart")
        composeRule.onNodeWithText("Cart").performClick()

        // R4 — review the cart
        waitForText("Total: $129.99")
        composeRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeRule.onNodeWithText("Checkout").performClick()

        // R5 — checkout
        waitForText("Place order")
        composeRule.onNodeWithText("Full name").performTextInput("Ada Lovelace")
        composeRule.onNodeWithText("Shipping address").performTextInput("221B Baker Street")
        composeRule.onNodeWithText("Place order").performClick()

        // R6 — confirmation with order reference
        waitForText("✅ Order placed!")
        composeRule.onNodeWithText("Order ORD-", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Continue shopping").performClick()

        // Back at the catalog; cart was emptied on order.
        waitForText("Aurora Headphones")
        composeRule.onNodeWithText("Cart").performClick()
        waitForText("Your cart is empty")
    }

    @Test
    fun backFromProductDetail_returnsToCatalog_noDeadEnd() {
        waitForText("Aurora Headphones")
        composeRule.onNodeWithText("Aurora Headphones").performClick()
        waitForText("Add to cart")

        Espresso.pressBack()

        waitForText("Pulse Earbuds") // a sibling card only shown on the grid
        composeRule.onNodeWithText("Add to cart").assertDoesNotExist()
    }

    @Test
    fun cartSurvivesTabSwitchesWithinSession() {
        // Add an item via the detail screen.
        waitForText("Aurora Headphones")
        composeRule.onNodeWithText("Aurora Headphones").performClick()
        waitForText("Add to cart")
        composeRule.onNodeWithText("Add to cart").performClick()
        waitForText("Added to cart")
        Espresso.pressBack()

        // Hop between tabs, then return to Cart — the item is still there.
        waitForText("Search")
        composeRule.onNodeWithText("Search").performClick()
        waitForText("Type to search")
        composeRule.onNodeWithText("Cart").performClick()

        waitForTextSubstring("Total:")
        composeRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
    }
}
