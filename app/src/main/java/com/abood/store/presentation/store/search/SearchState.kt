package com.abood.store.presentation.store.search

import com.abood.store.data.model.store.Products

data class SearchState(
    val query: String = "",
    val results: List<Products> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class SearchStateI(
    val query: String = "",
    val results: List<Products> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val noInternet: Boolean = false
)
