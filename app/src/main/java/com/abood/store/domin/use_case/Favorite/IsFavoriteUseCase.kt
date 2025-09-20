package com.abood.store.domin.use_case.Favorite

import com.abood.store.domin.repository.FavoriteRepository

class IsFavoriteUseCase(
    private val repository: FavoriteRepository
) {
    suspend operator fun invoke(productId: String): Boolean {
        return repository.isProductFavorite(productId)
    }
}
