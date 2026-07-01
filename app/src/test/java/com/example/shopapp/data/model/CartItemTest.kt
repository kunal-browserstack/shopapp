package com.example.shopapp.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit test for [CartItem.lineTotal]. Covers PRD R4 (cart totals). */
class CartItemTest {

    @Test
    fun lineTotal_isPriceTimesQuantity() {
        val item = CartItem(Product(1, "Aurora", "Audio", 129.99, "desc", 0), quantity = 3)
        assertEquals(389.97, item.lineTotal, 0.001)
    }

    @Test
    fun lineTotal_isZero_whenQuantityZero() {
        val item = CartItem(Product(1, "Aurora", "Audio", 129.99, "desc", 0), quantity = 0)
        assertEquals(0.0, item.lineTotal, 0.001)
    }
}
