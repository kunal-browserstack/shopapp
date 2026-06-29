package com.example.shopapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shopapp.data.repo.CartRepository
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        CartRepository.clear()
    }

    @After
    fun tearDown() {
        CartRepository.clear()
    }

    // T001 — App opens directly to catalog without login
    @Test
    fun appLaunch_showsCatalogWithoutLoginScreen() {
        // Home screen is shown immediately; no login prompt
        composeTestRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
    }

    // T002 — Products show name on catalog
    @Test
    fun homeScreen_productsDisplayNames() {
        composeTestRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pulse Earbuds").assertIsDisplayed()
    }

    // T003 — Tapping a product navigates to detail screen
    @Test
    fun homeScreen_tapProduct_navigatesToDetailScreen() {
        composeTestRule.onNodeWithText("Aurora Headphones").performClick()
        // Detail screen shows product name, price, and Add to cart button
        composeTestRule.onNodeWithText("Add to cart").assertIsDisplayed()
    }

    // T014 — Bottom nav tabs are visible on home screen
    @Test
    fun homeScreen_bottomNavTabsAreVisible() {
        composeTestRule.onNodeWithText("Home").assertIsDisplayed()
        composeTestRule.onNodeWithText("Search").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cart").assertIsDisplayed()
    }
}