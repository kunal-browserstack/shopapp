package com.example.shopapp.ui.home

import com.example.shopapp.data.repo.ProductRepository
import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit test for [HomeViewModel] — exposes the full catalog for the browse grid (PRD R1). */
class HomeViewModelTest {

    @Test
    fun products_exposesFullCatalog() {
        val viewModel = HomeViewModel()
        assertEquals(ProductRepository.products, viewModel.products.value)
    }
}
