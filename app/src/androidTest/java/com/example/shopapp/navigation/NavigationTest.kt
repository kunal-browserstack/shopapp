package com.example.shopapp.navigation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import com.example.shopapp.ShopApp
import com.example.shopapp.data.repo.CartRepository
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented navigation tests over the full [ShopApp]. Covers PRD R8 (predictable nav,
 * no dead ends, back never traps) and the skill's navigation-suite requirements: tab
 * switching, bottom-bar visibility rules, and system-back handling.
 */
class NavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun setUp() {
        CartRepository.clear()
        composeTestRule.setContent { ShopApp() }
    }

    @Test
    fun startsOnHome_withBottomBar() {
        composeTestRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeTestRule.onNodeWithText("Search").assertIsDisplayed() // bottom-nav label
    }

    @Test
    fun switchesToSearchTab() {
        composeTestRule.onNodeWithText("Search").performClick()
        composeTestRule.onNodeWithText("Type to search").assertIsDisplayed()
    }

    @Test
    fun switchesToCartTab() {
        composeTestRule.onNodeWithText("Cart").performClick()
        composeTestRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
    }

    @Test
    fun detailScreen_hidesBottomBar() {
        composeTestRule.onNodeWithText("Aurora Headphones").performClick()
        composeTestRule.onNodeWithText("Add to cart").assertIsDisplayed() // on detail
        // Bottom-nav labels are gone while off a top-level destination.
        composeTestRule.onNodeWithText("Search").assertDoesNotExist()
    }

    @Test
    fun systemBack_fromDetail_returnsToHome() {
        composeTestRule.onNodeWithText("Aurora Headphones").performClick()
        composeTestRule.onNodeWithText("Add to cart").assertIsDisplayed()
        Espresso.pressBack()
        composeTestRule.onNodeWithText("Search").assertIsDisplayed() // bottom bar back → home
    }
}
