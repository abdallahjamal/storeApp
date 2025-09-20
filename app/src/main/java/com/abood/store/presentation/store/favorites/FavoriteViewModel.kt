package com.abood.store.presentation.store.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abood.store.data.model.store.Products
import com.abood.store.data.model.store.favorite.AddFavoriteRequest
import com.abood.store.data.model.store.favorite.FavoriteItem
import com.abood.store.data.repository.StoreRepositoryImpl
import com.abood.store.domin.model.AppUseCase
import com.abood.store.domin.model.FavoriteUseCase
import com.abood.store.utils.ApiResult
import com.abood.store.utils.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject



@HiltViewModel
class FavoriteViewModelTest @Inject constructor(
    private val favoriteUseCase: FavoriteUseCase
) : ViewModel() {

    private val _favoriteProducts = MutableStateFlow<List<Products>>(emptyList())
    val favoriteProducts: StateFlow<List<Products>> = _favoriteProducts.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()


    fun addToFavorites(product: Products) {
        viewModelScope.launch {
            favoriteUseCase.addFavoriteUseCase(product)
            checkIfFavorite(product.id)
            loadFavoriteProducts()
        }
    }

    fun removeFromFavorites(productId: String) {
        viewModelScope.launch {
            favoriteUseCase.removeFavoriteUseCase(productId)
            _isFavorite.value = false
            loadFavoriteProducts()
        }
    }

    fun loadFavoriteProducts() {
        viewModelScope.launch {
            favoriteUseCase.getFavoritesUseCase()
                .collect { favorites ->
                    _favoriteProducts.value = favorites
                }
        }
    }

    private fun checkIfFavorite(productId: String) {
        viewModelScope.launch {
            val result = favoriteUseCase.isFavoriteUseCase(productId)
            _isFavorite.value = result
        }
    }
}



@HiltViewModel
class FavoriteViewModel @Inject constructor(
    private val appUseCase: AppUseCase,
    private val storeRepository: StoreRepositoryImpl
) : ViewModel() {

    private val _allFavoriteItems = MutableStateFlow<MutableList<FavoriteItem>>(mutableListOf())
    private val _favoriteItemsState = MutableStateFlow<UiState<List<FavoriteItem>>>(UiState.Loading)
    val favoriteItemsState: StateFlow<UiState<List<FavoriteItem>>> = _favoriteItemsState.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()


    private val _favoriteProductIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteProductIds: StateFlow<Set<String>> = _favoriteProductIds.asStateFlow()

    init {
        fetchFavoriteItems()
    }

    fun fetchFavoriteItems() {
        viewModelScope.launch {
            _favoriteItemsState.value = UiState.Loading

            val authToken = appUseCase.readAuthToken().firstOrNull().orEmpty()
            if (authToken.isEmpty()) {
                _favoriteItemsState.value = UiState.Error(Exception("Auth token not found. Please log in."))
                return@launch
            }

            when (val result = storeRepository.getFavoriteItems("Bearer $authToken")) {
                is ApiResult.Success -> {
                    val fetchedItems = result.data.data ?: emptyList()
                    _allFavoriteItems.value = fetchedItems.toMutableList()
                    _favoriteProductIds.value = fetchedItems.map { it.productId }.toSet()
                    _favoriteItemsState.value = UiState.Success(fetchedItems)
                }

                is ApiResult.Error -> {
                    _favoriteItemsState.value = UiState.Error(result.exception)
                }

                else -> Unit
            }
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun addFavorite(product: Products) {
        viewModelScope.launch {
            _actionMessage.value = null
            val authToken = appUseCase.readAuthToken().firstOrNull().orEmpty()
            if (authToken.isEmpty()) {
                _actionMessage.value = "Error: Auth token not found. Please log in."
                return@launch
            }

            if (_favoriteProductIds.value.contains(product.id)) {
                _actionMessage.value = "${product.name} is already in favorites."
                return@launch
            }

            val tempItem = createTempFavoriteItem(product)

            // ✅ Optimistic Add
            _allFavoriteItems.update {
                it.add(0, tempItem)
                it
            }
            _favoriteProductIds.update { it + product.id }
            _favoriteItemsState.value = UiState.Success(_allFavoriteItems.value.toList())
            _actionMessage.value = "Adding ${product.name} to favorites..."

            // API Call
            when (val result = storeRepository.addFavorite("Bearer $authToken",AddFavoriteRequest( product.id))) {
                is ApiResult.Success -> {
                    val actualItem = result.data.data
                    if (result.data.status.status && actualItem != null) {
                        _actionMessage.value = result.data.status.message ?: "${product.name} added to favorites."

                        val convertedItem = FavoriteItem(
                            id = actualItem.id,
                            userId = actualItem.userId,
                            productId = product.id,
                            productName = product.name,
                            productPrice = product.price,
                            productDescription = product.description ?: "",
                            productImageUrl = product.imageUrl
                        )


                        _allFavoriteItems.update { currentList ->
                            currentList.remove(tempItem)
                            currentList.add(0, convertedItem)
                            currentList
                        }
                        _favoriteProductIds.update { it + product.id }
                        _favoriteItemsState.value = UiState.Success(_allFavoriteItems.value.toList())
                    } else {
                        handleAddFavoriteFailure(tempItem, product.id, result.data.status.message)
                    }
                }

                is ApiResult.Error -> {
                    handleAddFavoriteFailure(tempItem, product.id, result.exception.message)
                }

                else -> Unit
            }
        }
    }

    private fun createTempFavoriteItem(product: Products): FavoriteItem {
        return FavoriteItem(
            id = "${product.id}_temp_${System.currentTimeMillis()}",
            userId = "",
            productId = product.id,
            productName = product.name,
            productPrice = product.price,
            productDescription = product.description ?: "",
            productImageUrl = product.imageUrl
        )
    }

    private fun handleAddFavoriteFailure(tempItem: FavoriteItem, productId: String, errorMsg: String?) {
        _allFavoriteItems.update { currentList ->
            currentList.remove(tempItem)
            currentList
        }
        _favoriteProductIds.update { it - productId }
        _favoriteItemsState.value = UiState.Success(_allFavoriteItems.value.toList())
        _actionMessage.value = "Failed to add to favorites: $errorMsg"
    }

    fun deleteFavorite(productId: String) {
        viewModelScope.launch {
            _actionMessage.value = null
            val authToken = appUseCase.readAuthToken().firstOrNull().orEmpty()
            if (authToken.isEmpty()) {
                _actionMessage.value = "Error: Auth token not found. Please log in."
                return@launch
            }

            val itemToRemove = _allFavoriteItems.value.find { it.productId == productId }

            // ✅ Optimistic Remove
            _allFavoriteItems.update { it.filter { it.productId != productId }.toMutableList() }
            _favoriteProductIds.update { it - productId }
            _favoriteItemsState.value = UiState.Success(_allFavoriteItems.value.toList())
            _actionMessage.value = "Removing product..."

            // API Call
            when (val result = storeRepository.deleteFavorite("Bearer $authToken", productId)) {
                is ApiResult.Success -> {
                    if (result.data.status.status) {
                        _actionMessage.value = result.data.status.message ?: "Product removed from favorites."
                    } else {
                        rollbackDelete(itemToRemove, result.data.status.message)
                    }
                }

                is ApiResult.Error -> {
                    rollbackDelete(itemToRemove, result.exception.message)
                }

                else -> Unit
            }
        }
    }

    private fun rollbackDelete(item: FavoriteItem?, errorMsg: String?) {
        item?.let {
            _allFavoriteItems.update {
                it.add(0, item)
                it
            }
            _favoriteProductIds.update { it + item.productId }
            _favoriteItemsState.value = UiState.Success(_allFavoriteItems.value.toList())
        }
        _actionMessage.value = "Failed to remove: $errorMsg"
    }
}


