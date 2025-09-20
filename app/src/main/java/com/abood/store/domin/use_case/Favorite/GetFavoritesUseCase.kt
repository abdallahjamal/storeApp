package com.abood.store.domin.use_case.Favorite

import com.abood.store.data.model.store.Products
import com.abood.store.domin.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow

class GetFavoritesUseCase(
    private val repository: FavoriteRepository,

) {
    operator fun invoke(): Flow<List<Products>> {
        return repository.getFavoriteProducts()
    }
}
