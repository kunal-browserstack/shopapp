package com.example.shopapp

import com.example.shopapp.data.model.Product
import com.example.shopapp.data.repo.CartRepository
import junit.framework.TestCase.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Ignore
import org.junit.Test

/**
 * R7 — Don't lose my cart (persistence).
 *
 * This requirement is NOT YET IMPLEMENTED in the current prototype. The cart lives in an
 * in-memory StateFlow (CartRepository) that is lost when the process restarts. These tests
 * document the expected behaviour once persistence ships (e.g., via SharedPreferences or Room).
 */
class CartPersistenceTest {

    @Before fun setUp() = CartRepository.clear()
    @After fun tearDown() = CartRepository.clear()

    @Test
    @Ignore("R7 not implemented — cart does NOT survive process restart today (launch blocker)")
    fun cart_survivesAppRestart_itemsRestoredFromStorage() {
        val product = Product(1, "Widget", "Tools", 10.00, "desc", 0)
        CartRepository.add(product, 2)
        // Simulate restart by re-reading repository state from persistent storage.
        // CartRepository.loadFromDisk()  ← does not exist yet
        val restored = CartRepository.items.value
        assertTrue("Cart must survive restart once R7 is implemented", restored.isNotEmpty())
    }

    @Test
    fun currentBehaviour_cartLostAfterClear() {
        val product = Product(1, "Widget", "Tools", 10.00, "desc", 0)
        CartRepository.add(product)
        CartRepository.clear()
        assertTrue(
            "Baseline: CartRepository.clear() empties cart (simulates process death in current impl)",
            CartRepository.items.value.isEmpty()
        )
    }
}
