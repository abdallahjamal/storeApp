package com.abood.store.presentation.store.search

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abood.store.R
import com.abood.store.data.model.store.Products
//import com.abood.store.data.repository.StoreRepository
import com.abood.store.data.repository.StoreRepositoryImpl
import com.abood.store.utils.ApiResult
import com.abood.store.utils.NetworkUtilsIn
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject



@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: StoreRepositoryImpl,
    private val networkUtils: NetworkUtilsIn,
    @ApplicationContext private val context: Context // يمكنك إزالة هذا إذا لم تعد تستخدم getString هنا مباشرةً
) : ViewModel() {

    var state by mutableStateOf(SearchStateI())
        private set

    private var cachedAllProducts: List<Products> = emptyList()


    private val _isInternetAvailable = MutableStateFlow(true)
    val isInternetAvailable: StateFlow<Boolean> = _isInternetAvailable.asStateFlow()

    init {

        networkUtils.observeInternetAvailability()
            .onEach { available ->
                _isInternetAvailable.value = available
                if (available && state.noInternet) {
                    getAllProduct()
                }
            }
            .launchIn(viewModelScope)

        // تحميل المنتجات عند التهيئة
        getAllProduct()
    }

    private fun getAllProduct() {
        viewModelScope.launch {
            state = state.copy(isLoading = true, error = null, noInternet = false)

            if (!_isInternetAvailable.value) {
                state = state.copy(
                    isLoading = false,
                    noInternet = true,
                    error = context.getString(R.string.no_internet_connection)
                )
                Log.d("TAG isInternetAvailable", "isInternetAvailable FALSE")
                return@launch
            }

            when (val result = repository.getAllProducts()) {
                is ApiResult.Success -> {
                    cachedAllProducts = result.data
                    state = state.copy(isLoading = false, noInternet = false)
                    if (state.query.isNotEmpty()) {
                        performSearch()
                    }
                }
                is ApiResult.Error -> {
                    val errorMessage = result.exception.message ?: context.getString(R.string.failed_to_load_products_for_search)
                    state = state.copy(
                        isLoading = false,
                        error = errorMessage,
                        noInternet = !_isInternetAvailable.value
                    )
                }
                ApiResult.Idle, ApiResult.Loading -> {

                }
            }
        }
    }

    fun onEvent(event: SearchEventI) {
        when (event) {
            SearchEventI.ClearSearch -> {
                state = SearchStateI()
                if (cachedAllProducts.isEmpty() && !isInternetAvailable.value) {
                    getAllProduct()
                }
            }
            SearchEventI.PerformSearch -> {
                performSearch()
            }
            SearchEventI.RetryLoadProducts -> {
                getAllProduct()
            }
            is SearchEventI.UpdateQuery -> {
                state = state.copy(query = event.query)
                if (cachedAllProducts.isEmpty() && _isInternetAvailable.value && state.error != null) {
                    getAllProduct()
                } else {
                    performSearch()
                }
            }
        }
    }

    private fun performSearch0() {


        if (cachedAllProducts.isEmpty() && state.error == null && !state.noInternet) {
            state = state.copy(isLoading = true)
            return
        }

        val filtered = cachedAllProducts.filter { product ->
            product.name.contains(state.query, ignoreCase = true) ||
                    product.type.contains(state.query, ignoreCase = true)
        }

        state = state.copy(results = filtered, isLoading = false)
    }

    private fun performSearch() {
        if (cachedAllProducts.isEmpty() && state.error == null && !state.noInternet) {
            state = state.copy(isLoading = true)
            return
        }

        val query = state.query.trim().lowercase()

        val filtered = cachedAllProducts.filter { product ->
            product.name.trim().lowercase().contains(query) ||
                    product.name_ar.trim().lowercase().contains(query) ||
                    product.type.trim().lowercase().contains(query) ||
                    product.type_ar.trim().lowercase().contains(query)
        }

        state = state.copy(results = filtered, isLoading = false)
    }

}
//
//@HiltViewModel
//class SearchViewModel212 @Inject constructor(
//    private val repository: StoreRepository,
//    private val networkUtils: NetworkUtilsIn,
//    @ApplicationContext private val context: Context
//
//) : ViewModel() {
//
//    var state by mutableStateOf(SearchStateI())
//        private set
//
//    private var cachedAllProducts: List<Products> = emptyList()
//
//    private var hasInternetErrorOccurred: Boolean = false
//
//    init {
//        getAllProduct()
//    }
//
//    private fun getAllProduct() {
//
//        viewModelScope.launch {
//            state = state.copy(isLoading = true, error = null, noInternet = false)
//            hasInternetErrorOccurred = false
//
////            if (!networkUtils.isInternetAvailable()) {
////                state = state.copy(
////                    isLoading = false,
////                    noInternet = true,
////                    error = context.getString(R.string.no_internet_connection)
////                )
////                Log.d("TAG isInternetAvailable","isInternetAvailable FALSE")
////                hasInternetErrorOccurred = true
////                return@launch
////            }
//
//
//            when (val result = repository.getAllProducts()) {
//                is ApiResult.Success -> {
//                    cachedAllProducts = result.data
//                    state = state.copy(isLoading = false, noInternet = false)
//
//                    if (state.query.isNotEmpty()) {
//                        performSearch()
//                    }
//                }
//                is ApiResult.Error -> {
//                    val errorMessage = result.exception.message ?: "فشل تحميل المنتجات للبحث."
//                    state = state.copy(
//                        isLoading = false,
//                        error = errorMessage,
//                        noInternet = false
//                    )
//                }
//                ApiResult.Idle, ApiResult.Loading -> {
//
//                }
//            }
//        }
//    }
//
//    fun onEvent(event: SearchEventI) {
//        when (event) {
//           SearchEventI.ClearSearch ->{
//                state = SearchStateI()
//            }
//           SearchEventI.PerformSearch ->{
//                if (hasInternetErrorOccurred) {
//                    getAllProduct()
//                } else {
//                    performSearch()
//                }
//            }
//           SearchEventI.RetryLoadProducts -> {
//                getAllProduct()
//            }
//            is SearchEventI.UpdateQuery -> {}
////           is SearchEventI.UpdateQuery -> {
////                state = state.copy(query = event.query)
////                if (hasInternetErrorOccurred && networkUtils.isInternetAvailable()) {
////                    getAllProduct()
////                } else {
////                    performSearch()
////                }
////            }
//        }
//    }
//
//    private fun performSearch() {
//
//        if (state.noInternet) {
//            return
//        }
//
//        if (cachedAllProducts.isEmpty() && state.error == null && !state.noInternet) {
//            state = state.copy(isLoading = true)
//            return
//        }
//
//        val filtered = cachedAllProducts.filter { product ->
//            product.name.contains(state.query, ignoreCase = true) ||
//                    product.type.contains(state.query, ignoreCase = true)
//        }
//
//        state = state.copy(results = filtered, isLoading = false)
//    }
//}



//SearchEventI.ClearSearch ->{
//
//    state = SearchStateI()
////                hasInternetErrorOccurred = false
////                if (cachedAllProducts.isEmpty() && !networkUtils.isInternetAvailable()) {
////                    getAllProduct()
////                }
//}
//
//@HiltViewModel
//class SearchViewModel1 @Inject constructor(
//    private val repository: StoreRepository
//) : ViewModel() {
//
//    var state by mutableStateOf(SearchState())
//        private set
//
//    private var cachedAllProducts: List<Products> = emptyList()
//
//    init {
//        getAllProduct()
//    }
//
//    private fun getAllProduct(){
//        viewModelScope.launch {
//            state = state.copy(isLoading = true, error = null)
//            when (val result = repository.getAllProducts()) {
//                is ApiResult.Success -> {
//                    cachedAllProducts = result.data
//                    state = state.copy(isLoading = false)
//                    if (state.query.isNotEmpty()) {
//                        performSearch()
//                    }
//                }
//                is ApiResult.Error -> {
//                    state = state.copy(isLoading = false, error = result.exception.message ?: "Failed to load products for search.")
//                }
//                ApiResult.Idle, ApiResult.Loading -> {
//
//                }
//            }
//        }
//    }
//
//    fun onEvent(event: SearchEvent) {
//        when (event) {
//            is SearchEvent.UpdateQuery -> {
//                state = state.copy(query = event.query)
//                performSearch()
//            }
//            SearchEvent.PerformSearch -> {
//                performSearch()
//            }
//            SearchEvent.ClearSearch -> {
//                state = SearchState()
//            }
//        }
//    }
//
//    private fun performSearch() {
//
//        if (cachedAllProducts.isEmpty() && state.error == null) {
//            state = state.copy(isLoading = true)
//            return
//        }
//
//        val filtered = cachedAllProducts.filter { product ->
//            product.name.contains(state.query, ignoreCase = true) ||
//                    product.type.contains(state.query, ignoreCase = true)
//        }
//
//        state = state.copy(results = filtered, isLoading = false)
//    }
//}
