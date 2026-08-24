package com.example.shopapp.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shopapp.theme.ShopAppTheme
import com.example.shopapp.ui.search.SearchScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SearchScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun launch(onProductClick: (Int) -> Unit = {}) {
        composeRule.setContent { ShopAppTheme { SearchScreen(onProductClick = onProductClick) } }
    }

    @Test
    fun emptyQueryShowsPrompt() {
        launch()
        composeRule.onNodeWithText("Type to search").assertIsDisplayed()
    }

    @Test
    fun typingFiltersResults() {
        launch()
        composeRule.onNodeWithText("Search products").performTextInput("aurora")
        composeRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
    }

    @Test
    fun categoryQueryShowsAllCategoryItems() {
        launch()
        composeRule.onNodeWithText("Search products").performTextInput("Power")
        composeRule.onNodeWithText("Volt Power Bank").assertIsDisplayed()
        composeRule.onNodeWithText("Spark Charger").assertIsDisplayed()
    }

    @Test
    fun noMatchShowsNoResultsState()  {
        launch()
        composeRule.onNodeWithText("Search products").performTextInput("zzzzz")
        composeRule.onNodeWithText("No results for \"zzzzz\"").assertIsDisplayed()
    }

    @Test
    fun clickingResultReportsProductId() {
        var clickedId = -1
        launch(onProductClick = { clickedId = it })
        composeRule.onNodeWithText("Search products").performTextInput("aurora")
        composeRule.onNodeWithText("Aurora Headphones").performClick()
        assertEquals(1, clickedId)
    }
}
