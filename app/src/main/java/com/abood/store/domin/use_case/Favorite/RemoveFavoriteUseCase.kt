package com.abood.store.domin.use_case.Favorite

import com.abood.store.domin.repository.FavoriteRepository

class RemoveFavoriteUseCase(
    private val repository: FavoriteRepository
) {
    suspend operator fun invoke(productId: String) {
        repository.removeFromFavorites(productId)
    }
}
