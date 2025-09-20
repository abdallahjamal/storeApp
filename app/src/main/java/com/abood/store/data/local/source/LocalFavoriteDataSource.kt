package com.abood.store.data.local.source


import com.abood.store.data.local.dao.FavoriteDao
import com.abood.store.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LocalFavoriteDataSource @Inject constructor(
    private val favoriteDao: FavoriteDao
) {

    suspend fun insertFavorite(item: FavoriteEntity) {
        favoriteDao.insertFavorite(item)
    }

    suspend fun deleteFavoriteById(productId: String) {
        favoriteDao.deleteFavoriteById(productId)
    }

    fun getAllFavorites(): Flow<List<FavoriteEntity>> {
        return favoriteDao.getAllFavorites()
    }

    suspend fun isFavorite(productId: String): Boolean {
        return favoriteDao.isFavorite(productId)
    }
}