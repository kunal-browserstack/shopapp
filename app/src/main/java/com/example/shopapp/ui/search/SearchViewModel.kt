package com.example.shopapp.ui.search

import androidx.lifecycle.ViewModel
import com.example.shopapp.data.model.Product
import com.example.shopapp.data.repo.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SearchUiState(
    val query: String = "",
    val results: List<Product> = emptyList(),
)

class SearchViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun onQueryChange(query: String) {
        _uiState.value = SearchUiState(query = query, results = ProductRepository.search(query))
    }
}
