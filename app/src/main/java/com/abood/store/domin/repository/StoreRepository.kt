package com.abood.store.domin.repository

import com.abood.store.data.model.common.ApiResponse
import com.abood.store.data.model.store.Category
import com.abood.store.data.model.store.Products
import com.abood.store.data.model.store.cart.AddUpdateCartRequest
import com.abood.store.data.model.store.cart.CartItemApi
import com.abood.store.data.model.store.cart.UpdateCartQuantityRequest
import com.abood.store.data.model.store.copone.ApplyCouponRequest
import com.abood.store.data.model.store.copone.CartResponseData
import com.abood.store.data.model.store.favorite.AddFavoriteRequest
import com.abood.store.data.model.store.favorite.AddFavoriteResponseData
import com.abood.store.data.model.store.favorite.FavoriteItem
import com.abood.store.utils.ApiResult

interface StoreRepository {

    suspend fun getCategories(): ApiResult<List<Category>>

    suspend fun getAllProducts(): ApiResult<List<Products>>

    suspend fun getProductsById(productId: String): ApiResult<Products>


    suspend fun getProductsByCategory(categoryId: String): ApiResult<List<Products>>


    // --- Cart Endpoints ---
    suspend fun addUpdateCart(authToken: String, request: AddUpdateCartRequest): ApiResult<ApiResponse<CartItemApi>>

    suspend fun getCartItems(authToken: String): ApiResult<ApiResponse<CartResponseData>>

    suspend fun deleteCartItem(authToken: String, cartItemId: String): ApiResult<ApiResponse<Void>>

    suspend fun applyCoupon(authToken: String, request: ApplyCouponRequest): ApiResult<ApiResponse<CartResponseData>>

    suspend fun useCoupon(
        authToken: String,
        couponCode: String
    ): ApiResult<ApiResponse<Unit>>


    suspend fun checkout(authToken: String): ApiResult<ApiResponse<Unit>>


    suspend fun addFavorite(authToken: String, request: AddFavoriteRequest): ApiResult<ApiResponse<AddFavoriteResponseData>>

    suspend fun getFavoriteItems(authToken: String): ApiResult<ApiResponse<List<FavoriteItem>>>

    suspend fun deleteFavorite(authToken: String, productId: String): ApiResult<ApiResponse<Unit>>


}