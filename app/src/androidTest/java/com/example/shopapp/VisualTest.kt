package com.example.shopapp

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.data.repo.ProductRepository
import com.example.shopapp.theme.ShopAppTheme
import com.example.shopapp.ui.cart.CartScreen
import com.example.shopapp.ui.checkout.CheckoutScreen
import com.example.shopapp.ui.checkout.ConfirmationScreen
import com.example.shopapp.ui.detail.ProductDetailScreen
import com.example.shopapp.ui.home.HomeScreen
import com.example.shopapp.ui.search.SearchScreen
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * Visual smoke tests: renders each screen on the real device, asserts it actually painted
 * content (not a blank frame), and saves a PNG to the app's external files dir for review.
 * ponytail: no golden comparison yet — add Dropshots when reference-image management is needed.
 */
@RunWith(AndroidJUnit4::class)
class VisualTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Before fun setUp() = CartRepository.clear()
    @After fun tearDown() = CartRepository.clear()

    private fun setThemedContent(content: @Composable () -> Unit) {
        composeRule.setContent { ShopAppTheme { content() } }
    }

    private fun captureAndVerify(name: String) {
        composeRule.waitForIdle()
        val image = composeRule.onRoot().captureToImage().asAndroidBitmap()
        val bitmap = image.copy(Bitmap.Config.ARGB_8888, false) ?: image
        assertTrue("screenshot has no size", bitmap.width > 0 && bitmap.height > 0)

        // Sample pixels; a rendered screen has many distinct colors, a blank frame has ~1.
        val colors = HashSet<Int>()
        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                colors.add(bitmap.getPixel(x, y))
                x += 20
            }
            y += 20
        }
        assertTrue("screen '$name' rendered blank (${colors.size} colors)", colors.size > 5)

        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val dir = File(context.getExternalFilesDir(null), "screenshots").apply { mkdirs() }
        FileOutputStream(File(dir, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun homeScreen() {
        setThemedContent { HomeScreen(onProductClick = {}) }
        captureAndVerify("home")
    }

    @Test
    fun searchScreenWithResults() {
        setThemedContent { SearchScreen(onProductClick = {}) }
        composeRule.onNodeWithText("Search products").performTextInput("audio")
        captureAndVerify("search_results")
    }

    @Test
    fun productDetailScreen() {
        setThemedContent { ProductDetailScreen(productId = 1) }
        captureAndVerify("product_detail")
    }

    @Test
    fun cartScreenWithItems() {
        CartRepository.add(ProductRepository.products[0], 2)
        CartRepository.add(ProductRepository.products[4], 1)
        setThemedContent { CartScreen(onCheckout = {}) }
        captureAndVerify("cart_filled")
    }

    @Test
    fun checkoutScreenWithValidationErrors() {
        setThemedContent { CheckoutScreen(onOrderPlaced = {}) }
        composeRule.onNodeWithText("Place order").performClick()
        captureAndVerify("checkout_errors")
    }

    @Test
    fun confirmationScreen() {
        setThemedContent { ConfirmationScreen(orderNumber = "ORD-123456", onContinue = {}) }
        captureAndVerify("confirmation")
    }
}
