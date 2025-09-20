package com.abood.store.domin.repository

import com.abood.store.data.model.store.Products
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {

    suspend fun addToFavorites(product: Products)

    suspend fun removeFromFavorites(productId: String)

    fun getFavoriteProducts(): Flow<List<Products>>

    suspend fun isProductFavorite(productId: String): Boolean
}