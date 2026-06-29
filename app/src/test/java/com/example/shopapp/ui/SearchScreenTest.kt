package com.example.shopapp.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shopapp.ui.search.SearchScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** R3 — Search catalog */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class SearchScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    @Test
    fun initial_showsTypeToSearchPrompt() {
        composeTestRule.setContent {
            SearchScreen(onProductClick = {})
        }
        composeTestRule.onNodeWithText("Type to search").assertIsDisplayed()
    }

    @Test
    fun query_matchesAudioCategory_showsResults() {
        composeTestRule.setContent {
            SearchScreen(onProductClick = {})
        }
        composeTestRule.onNodeWithText("Search products").performTextInput("Audio")
        composeTestRule.onNodeWithText("Type to search").assertDoesNotExist()
    }

    @Test
    fun query_noMatch_showsNoResultsMessage() {
        composeTestRule.setContent {
            SearchScreen(onProductClick = {})
        }
        composeTestRule.onNodeWithText("Search products").performTextInput("xyznonexistent")
        composeTestRule.onNodeWithText("No results for \"xyznonexistent\"").assertIsDisplayed()
    }
}
