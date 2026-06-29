package com.example.shopapp

import com.example.shopapp.data.repo.ProductRepository
import com.example.shopapp.ui.home.HomeViewModel
import junit.framework.TestCase.assertEquals
import org.junit.Test

/** R1 — Browse catalog */
class HomeViewModelTest {

    @Test
    fun products_exposesFullCatalog() {
        val vm = HomeViewModel()
        assertEquals(ProductRepository.products.size, vm.products.value.size)
    }

    @Test
    fun products_containsExpectedItems() {
        val vm = HomeViewModel()
        val ids = vm.products.value.map { it.id }
        assertEquals(ProductRepository.products.map { it.id }, ids)
    }
}
