package com.abood.store.presentation.store.home

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abood.store.R
import com.abood.store.data.model.store.Category
import com.abood.store.data.model.store.Products
import com.abood.store.data.model.store.favorite.AddFavoriteRequest
//import com.abood.store.data.repository.StoreRepository
import com.abood.store.data.repository.StoreRepositoryImpl
import com.abood.store.domin.model.AppUseCase
import com.abood.store.utils.ApiResult
import com.abood.store.utils.NetworkUtils
import com.abood.store.utils.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject


import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update



@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: StoreRepositoryImpl,
    @ApplicationContext private val context: Context
) : ViewModel() {

    var categoryState by mutableStateOf<UiState<List<Category>>>(UiState.Loading)
        private set

    var productsState by mutableStateOf<UiState<List<Products>>>(UiState.Loading)
        private set

    private val _selectedCategoryId = MutableStateFlow<String?>(null)
    val selectedCategoryId = _selectedCategoryId.asStateFlow()

    private var allProducts: List<Products> = emptyList()

    init {
        loadInitialData()
    }

    fun retry() {
        if (categoryState is UiState.Success && productsState is UiState.Success) return
        loadInitialData()
    }

    private fun loadInitialData() {
        if (!hasInternet()) {
            val noInternetException = Exception(context.getString(R.string.no_internet_connection))
            setErrorState("category", noInternetException)
            setErrorState("product", noInternetException)
            return
        }

        getCategories()
        getAllProducts()
    }

    private fun getCategories() {
        categoryState = UiState.Loading

        viewModelScope.launch {
            when (val result = repository.getCategories()) {
                is ApiResult.Success -> {
                    val categories = result.data
                    categoryState = UiState.Success(categories)

                    if (categories.isNotEmpty() && _selectedCategoryId.value == null) {
                        val firstCategoryId = categories.first().id
                        _selectedCategoryId.value = firstCategoryId
                        filterProductsByCategory(firstCategoryId)
                    }
                }

                is ApiResult.Error -> {
                    setErrorState("category", result.exception)
                }

                else -> Unit
            }
        }
    }

    private fun getAllProducts() {
        productsState = UiState.Loading

        viewModelScope.launch {

            when (val result = repository.getAllProducts()) {
                is ApiResult.Success -> {
                    allProducts = result.data

                    _selectedCategoryId.value?.let {
                        filterProductsByCategory(it)
                    } ?: run {
                        // لا تعرض المنتجات بدون تصنيف محدد
                        setErrorState("product", Exception(context.getString(R.string.empty_prodcut)))
                    }
                }

                is ApiResult.Error -> {
                    setErrorState("product", result.exception)
                }

                else -> Unit
            }
        }
    }

    fun filterProductsByCategory(categoryId: String) {
        _selectedCategoryId.update { categoryId }

        val filtered = allProducts.filter { it.categoryId == categoryId }

        if (filtered.isEmpty()) {
            setErrorState("product", Exception(context.getString(R.string.empty_prodcut)))
        } else {
            productsState = UiState.Success(filtered)
        }
    }

    private fun hasInternet(): Boolean {
        return NetworkUtils.isInternetAvailable(context)
    }

    private fun setErrorState(type: String, exception: Throwable) {
        when (type) {
            "category" -> categoryState = UiState.Error(exception)
            "product" -> productsState = UiState.Error(exception)
        }
    }
}
