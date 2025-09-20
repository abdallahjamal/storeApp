package com.abood.store.presentation.store.search

sealed class SearchEvent {
    data class UpdateQuery(val query: String) : SearchEvent()
    object PerformSearch : SearchEvent()
    object ClearSearch : SearchEvent()
}

sealed class SearchEventI {
    data class UpdateQuery(val query: String) : SearchEventI()
    object PerformSearch : SearchEventI()
    object ClearSearch : SearchEventI()
    object RetryLoadProducts : SearchEventI()
}