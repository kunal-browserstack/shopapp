package com.example.shopapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shopapp.data.repo.CartRepository
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductDetailScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        CartRepository.clear()
        // Navigate to Aurora Headphones detail
        composeTestRule.onNodeWithText("Aurora Headphones").performClick()
    }

    @After
    fun tearDown() {
        CartRepository.clear()
    }

    // T004 — Detail shows name, price, description
    @Test
    fun productDetail_showsNamePriceAndDescription() {
        composeTestRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeTestRule.onNodeWithText("$129.99").assertIsDisplayed()
        composeTestRule.onNodeWithText("Over-ear wireless headphones with active noise cancelling.").assertIsDisplayed()
    }

    // T005 — Default quantity is 1
    @Test
    fun productDetail_defaultQuantityIsOne() {
        composeTestRule.onNodeWithText("1").assertIsDisplayed()
    }

    // T005 — Increment quantity
    @Test
    fun productDetail_incrementButton_increasesQuantity() {
        composeTestRule.onNodeWithText("+").performClick()
        composeTestRule.onNodeWithText("2").assertIsDisplayed()
    }

    // T005 — Decrement cannot go below 1
    @Test
    fun productDetail_decrementAtOne_doesNotGoBelowOne() {
        composeTestRule.onNodeWithText("-").performClick()
        // Quantity should remain 1
        composeTestRule.onNodeWithText("1").assertIsDisplayed()
    }

    // T006 — Add to cart shows snackbar confirmation
    @Test
    fun productDetail_addToCart_showsSnackbarConfirmation() {
        composeTestRule.onNodeWithText("Add to cart").performClick()
        composeTestRule.onNodeWithText("Added to cart").assertIsDisplayed()
    }

    // T022 — Back navigation returns to catalog
    @Test
    fun productDetail_backNavigation_returnsToCatalog() {
        // Dispatch a real system back event so NavDisplay's predictive-back handler
        // intercepts it. Calling onBackPressedDispatcher.onBackPressed() directly does
        // not trigger that handler and would finish the Activity instead.
        Espresso.pressBack()
        composeTestRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pulse Earbuds").assertIsDisplayed()
    }
}