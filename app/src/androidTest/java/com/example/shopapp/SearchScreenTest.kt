package com.example.shopapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextClearance
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shopapp.data.repo.CartRepository
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SearchScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        CartRepository.clear()
        composeTestRule.onNodeWithText("Search").performClick()
    }

    @After
    fun tearDown() {
        CartRepository.clear()
    }

    // T009 — Empty state shown before typing
    @Test
    fun searchScreen_initialState_showsTypeToSearch() {
        composeTestRule.onNodeWithText("Type to search").assertIsDisplayed()
    }

    // T007 — Results filter as user types
    @Test
    fun searchScreen_typingProductName_showsMatchingResults() {
        composeTestRule.onNodeWithText("Search products").performTextInput("Headphones")
        composeTestRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
    }

    // T008 — Search by category
    @Test
    fun searchScreen_typingCategory_showsProductsInCategory() {
        composeTestRule.onNodeWithText("Search products").performTextInput("Audio")
        composeTestRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pulse Earbuds").assertIsDisplayed()
    }

    // T009 — No-results state
    @Test
    fun searchScreen_unmatchedQuery_showsNoResultsMessage() {
        composeTestRule.onNodeWithText("Search products").performTextInput("xyznotaproduct")
        composeTestRule.onNodeWithText("No results for \"xyznotaproduct\"").assertIsDisplayed()
    }

    // T003 — Tapping search result navigates to product detail
    @Test
    fun searchScreen_tapResult_navigatesToProductDetail() {
        composeTestRule.onNodeWithText("Search products").performTextInput("Headphones")
        composeTestRule.onNodeWithText("Aurora Headphones").performClick()
        composeTestRule.onNodeWithText("Add to cart").assertIsDisplayed()
    }

    // T032 — Clearing search resets to empty state
    @Test
    fun searchScreen_clearingInput_resetsToEmptyState() {
        composeTestRule.onNodeWithText("Search products").performTextInput("Audio")
        composeTestRule.onNodeWithText("Search products").performTextClearance()
        composeTestRule.onNodeWithText("Type to search").assertIsDisplayed()
    }
}