package com.example.shopapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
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

@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before fun setUp() = CartRepository.clear()
    @After fun tearDown() = CartRepository.clear()

    @Test
    fun bottomBarShowsAllTabsAndOpensToCatalog() {
        composeRule.onNodeWithText("Home").assertIsDisplayed()
        composeRule.onNodeWithText("Search").assertIsDisplayed()
        composeRule.onNodeWithText("Cart").assertIsDisplayed()
        composeRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
    }

    @Test
    fun tabSwitchingReachesEachScreen() {
        composeRule.onNodeWithText("Search").performClick()
        composeRule.onNodeWithText("Type to search").assertIsDisplayed()
        composeRule.onNodeWithText("Cart").performClick()
        composeRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
        composeRule.onNodeWithText("Home").performClick()
        composeRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
    }

    @Test
    fun emptyCartHasNoCheckoutPath() {
        composeRule.onNodeWithText("Cart").performClick()
        composeRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
        composeRule.onNodeWithText("Checkout").assertDoesNotExist()
    }

    @Test
    fun productDetailHidesBottomBarAndBackReturnsToGrid() {
        composeRule.onNodeWithText("Aurora Headphones").performClick()
        composeRule.onNodeWithText("Add to cart").assertIsDisplayed()
        composeRule.onNodeWithText("Home").assertDoesNotExist()

        Espresso.pressBack()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Home").assertIsDisplayed()
        composeRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
    }

    @Test
    fun searchStateSurvivesTabSwitch() {
        composeRule.onNodeWithText("Search").performClick()
        composeRule.onNodeWithText("Search products").performTextInput("aurora")
        composeRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()

        composeRule.onNodeWithText("Home").performClick()
        composeRule.onNodeWithText("Search").performClick()
        composeRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
    }

    @Test
    fun backFromSecondTabReturnsToFirstTab() {
        composeRule.onNodeWithText("Cart").performClick()
        composeRule.onNodeWithText("Your cart is empty").assertIsDisplayed()
        Espresso.pressBack()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Aurora Headphones").assertIsDisplayed()
    }
}
