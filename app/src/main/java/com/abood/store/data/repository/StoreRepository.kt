package com.abood.store.data.repository

import com.abood.store.data.api.StoreApiService
import com.abood.store.data.model.common.ApiResponse
import com.abood.store.data.model.store.Products
import com.abood.store.data.model.store.cart.AddUpdateCartRequest
import com.abood.store.data.model.store.cart.CartItemApi
import com.abood.store.data.model.store.cart.UpdateCartQuantityRequest
import com.abood.store.data.model.store.copone.ApplyCouponRequest
import com.abood.store.data.model.store.copone.CartResponseData
import com.abood.store.data.model.store.favorite.AddFavoriteRequest
import com.abood.store.data.model.store.favorite.AddFavoriteResponseData
import com.abood.store.domin.repository.StoreRepository
import com.abood.store.utils.ApiResult
import javax.inject.Inject

class StoreRepositoryImpl @Inject constructor(
    private val api: StoreApiService,
) : StoreRepository {


    override suspend fun getCategories() = api.getAllCategories()
    override suspend fun getAllProducts() = api.getAllProducts()
    override suspend fun getProductsById(productId: String): ApiResult<Products> {
        return api.getProductsById(productId)
    }

    override suspend fun getProductsByCategory(categoryId: String) =
        api.getProductsByCategory(categoryId)


    // --- Favorite Operations ---

    override suspend fun getFavoriteItems(authToken: String) = api.getFavoriteItems(authToken)

   override suspend fun deleteFavorite(authToken: String, productId: String) =
        api.deleteFavorite(authToken, productId)

    override suspend fun addFavorite(
        authToken: String,
        request: AddFavoriteRequest,
    ): ApiResult<ApiResponse<AddFavoriteResponseData>> {
        return api.addFavorite(authToken, request)
    }


    override suspend fun addUpdateCart(
        authToken: String,
        request: AddUpdateCartRequest,
    ): ApiResult<ApiResponse<CartItemApi>> {
        return api.addUpdateCart(authToken, request)
    }
    override suspend fun deleteCartItem(authToken: String, cartItemId: String) =
        api.deleteCartItem(authToken, cartItemId)

    override suspend fun getCartItems(authToken: String) = api.getCartItems(authToken)

    override suspend fun applyCoupon(
        authToken: String,
        request: ApplyCouponRequest,
    ): ApiResult<ApiResponse<CartResponseData>> {
        return api.applyCoupon(authToken, request)
    }

    override suspend fun useCoupon(
        authToken: String,
        couponCode: String
    ): ApiResult<ApiResponse<Unit>> {
        return api.useCoupon(authToken, couponCode)
    }

    override suspend fun checkout(authToken: String): ApiResult<ApiResponse<Unit>> {
        return api.checkout(authToken)
    }


//
//    suspend fun applyCoupon(authToken: String, couponCode: String) =
//        api.applyCoupon(authToken, ApplyCouponRequest(couponCode))


    // --- Cart Operations ---
//    suspend fun addUpdateCart(authToken: String, productId: String, quantity: Int, size: String?) =
//        api.addUpdateCart(authToken, AddUpdateCartRequest(productId, quantity, size))



//    suspend fun addFavorite(authToken: String, productId: String) =
//        api.addFavorite(authToken, AddFavoriteRequest(productId))

}