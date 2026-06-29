package com.example.shopapp

import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.data.repo.ProductRepository
import com.example.shopapp.data.repo.totalCount
import com.example.shopapp.data.repo.totalPrice
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CartRepositoryTest {

    private val p1 = ProductRepository.getById(1)!!
    private val p2 = ProductRepository.getById(2)!!

    @Before fun setup() = CartRepository.clear()
    @After fun teardown() = CartRepository.clear()

    @Test
    fun add_newProduct_appendsItem() {
        CartRepository.add(p1)
        assertEquals(1, CartRepository.items.value.size)
        assertEquals(1, CartRepository.items.value.first().quantity)
    }

    @Test
    fun add_sameProduct_increasesQuantity() {
        CartRepository.add(p1, 2)
        CartRepository.add(p1, 3)
        assertEquals(1, CartRepository.items.value.size)
        assertEquals(5, CartRepository.items.value.first().quantity)
    }

    @Test
    fun updateQuantity_toZero_removesItem() {
        CartRepository.add(p1)
        CartRepository.updateQuantity(p1.id, 0)
        assertEquals(0, CartRepository.items.value.size)
    }

    @Test
    fun remove_dropsItem() {
        CartRepository.add(p1)
        CartRepository.add(p2)
        CartRepository.remove(p1.id)
        assertEquals(1, CartRepository.items.value.size)
        assertEquals(p2.id, CartRepository.items.value.first().product.id)
    }

    @Test
    fun totals_computeCorrectly() {
        CartRepository.add(p1, 2)
        CartRepository.add(p2, 1)
        assertEquals(3, CartRepository.items.value.totalCount())
        assertEquals(339.97, CartRepository.items.value.totalPrice(), 0.001)
    }

    @Test
    fun add_negativeQuantity_doesNothing() {
        CartRepository.add(p1, -1)
        assertEquals(0, CartRepository.items.value.size)
    }

    @Test
    fun updateQuantity_nonExistentProduct_doesNothing() {
        CartRepository.add(p1)
        CartRepository.updateQuantity(999, 5)
        assertEquals(1, CartRepository.items.value.size)
    }

    @Test
    fun updateQuantity_negativeQuantity_removesItem() {
        CartRepository.add(p1)
        CartRepository.updateQuantity(p1.id, -3)
        assertEquals(0, CartRepository.items.value.size)
    }
}
