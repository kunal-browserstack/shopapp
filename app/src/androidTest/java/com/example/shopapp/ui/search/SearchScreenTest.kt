package com.example.shopapp.ui.search

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented UI behavior tests for SearchScreen — PRD R3 (search the catalog):
 * empty state, live filtering, and no-results state.
 */
class SearchScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun blankQuery_showsTypeToSearchPrompt() {
        composeRule.setContent { SearchScreen(onProductClick = {}) }

        composeRule.onNodeWithText("Type to search").assertIsDisplayed()
    }

    @Test
    fun typingQuery_filtersResultsLive() {
        composeRule.setContent { SearchScreen(onProductClick = {}) }

        composeRule.onNodeWithText("Search products").performTextInput("Audio")

        composeRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeRule.onNodeWithText("Nimbus Speaker").assertIsDisplayed()
    }

    @Test
    fun noMatch_showsNoResultsState() {
        composeRule.setContent { SearchScreen(onProductClick = {}) }

        composeRule.onNodeWithText("Search products").performTextInput("zzqq")

        composeRule.onNodeWithText("No results for \"zzqq\"").assertIsDisplayed()
    }
}
