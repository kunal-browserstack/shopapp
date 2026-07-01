package com.example.shopapp.ui.home

import com.example.shopapp.data.repo.ProductRepository
import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit test for [HomeViewModel]. Covers PRD R1 (browse the catalog). */
class HomeViewModelTest {

    @Test
    fun products_exposeFullCatalog() {
        val viewModel = HomeViewModel()
        assertEquals(ProductRepository.products, viewModel.products.value)
    }
}
