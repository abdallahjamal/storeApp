package com.abood.store.domin.model

import com.abood.store.domin.use_case.Favorite.AddFavoriteUseCase
import com.abood.store.domin.use_case.Favorite.GetFavoritesUseCase
import com.abood.store.domin.use_case.Favorite.IsFavoriteUseCase
import com.abood.store.domin.use_case.Favorite.RemoveFavoriteUseCase

data  class FavoriteUseCase (
    val addFavoriteUseCase: AddFavoriteUseCase,
    val removeFavoriteUseCase: RemoveFavoriteUseCase,
    val getFavoritesUseCase: GetFavoritesUseCase,
    val isFavoriteUseCase: IsFavoriteUseCase
)