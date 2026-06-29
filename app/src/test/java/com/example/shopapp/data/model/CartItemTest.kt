package com.example.shopapp.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit tests for [CartItem.lineTotal] — the per-line price used in cart totals (PRD R4). */
class CartItemTest {

    private val product = Product(1, "Aurora Headphones", "Audio", 129.99, "desc", 0)

    @Test
    fun lineTotal_isPriceTimesQuantity() {
        assertEquals(389.97, CartItem(product, 3).lineTotal, 0.001)
    }

    @Test
    fun lineTotal_forSingleUnit_equalsPrice() {
        assertEquals(129.99, CartItem(product, 1).lineTotal, 0.001)
    }
}
