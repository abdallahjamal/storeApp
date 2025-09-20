package com.abood.store.domin.use_case.Favorite

import com.abood.store.data.model.store.Products
import com.abood.store.domin.repository.FavoriteRepository

class AddFavoriteUseCase(
    private val repository: FavoriteRepository
) {
    suspend operator fun invoke(product: Products) {
        repository.addToFavorites(product)
    }
}
