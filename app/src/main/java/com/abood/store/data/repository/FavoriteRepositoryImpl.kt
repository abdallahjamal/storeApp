package com.abood.store.data.repository

import com.abood.store.data.local.mapper.toFavoriteEntity
import com.abood.store.data.local.mapper.toProduct
import com.abood.store.data.local.source.LocalFavoriteDataSource
import com.abood.store.data.model.store.Products
import com.abood.store.domin.repository.FavoriteRepository
import com.abood.store.domin.repository.StoreRepository
import com.abood.store.utils.ApiResult
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject



class FavoriteRepositoryImpl @Inject constructor(
    private val localDataSource: LocalFavoriteDataSource,
    private val remoteDataSource: StoreRepository // ✅ أضف هذا
) : FavoriteRepository {

    override suspend fun addToFavorites(product: Products) {
        localDataSource.insertFavorite(product.toFavoriteEntity())
    }

    override suspend fun removeFromFavorites(productId: String) {
        localDataSource.deleteFavoriteById(productId)
    }

//    override fun getFavoriteProducts(): Flow<List<Products>> {
//        return localDataSource.getAllFavorites().map { entities ->
//            entities.map { it.toProduct() }
//        }
//    }

//    override fun getFavoriteProducts(): Flow<List<Products>> = flow {
//        val entities = localDataSource.getAllFavorites().first() // أو collectLatest
//        val updatedProducts = entities.mapNotNull { entity ->
//            when (val result = remoteDataSource.getProductsById(entity.productId)) {
//                is ApiResult.Success -> result.data
//                else -> null
//            }
//        }
//        emit(updatedProducts)
//    }

    override fun getFavoriteProducts(): Flow<List<Products>> = flow {
        val entities = localDataSource.getAllFavorites().first()

        val updatedProducts = coroutineScope {
            entities.map { entity ->
                async {
                    when (val result = remoteDataSource.getProductsById(entity.productId)) {
                        is ApiResult.Success -> result.data
                        else -> entity.toProduct()
                    }
                }
            }.awaitAll()
        }

        emit(updatedProducts)
    }


    override suspend fun isProductFavorite(productId: String): Boolean {
        return localDataSource.isFavorite(productId)
    }
}