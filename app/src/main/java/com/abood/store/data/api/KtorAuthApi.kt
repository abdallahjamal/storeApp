package com.abood.store.data.api

import com.abood.store.data.model.common.ApiResponse
import com.abood.store.data.model.auth.AuthResponse
import com.abood.store.data.model.auth.LoginRequest
//import com.abood.store.data.model.auth.SignupRequest
import com.abood.store.data.model.auth.UpdateProfileRequest
import com.abood.store.data.model.auth.UserData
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
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import java.time.Duration

class KtorAuthApi : AuthApiService, StoreApiService {

    private val client = HttpClient(OkHttp) {
        defaultRequest {
            url("https://my-node-app-production-a626.up.railway.app/")
        }

        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }

        engine {
            config {
                callTimeout(Duration.ofMillis(30_000))
                connectTimeout(Duration.ofMillis(10_000))
                readTimeout(Duration.ofMillis(30_000))
                writeTimeout(Duration.ofMillis(30_000))
            }
        }
    }

    override suspend fun login(
      userData: UserData
    ): ApiResult<ApiResponse<AuthResponse>> {
        return try {
            val res = client.post("auth/login") {
                contentType(ContentType.Application.Json)
                setBody(userData)
            }
            ApiResult.Success(res.body<ApiResponse<AuthResponse>>())
        } catch (e: Exception) {
            ApiResult.Error(e)
        }
    }

    override suspend fun signup(
      userData: UserData
    ): ApiResult<ApiResponse<AuthResponse>> {
        return try {
            val res = client.post("auth/signup") {
                contentType(ContentType.Application.Json)
                setBody(userData)
            }
            ApiResult.Success(res.body<ApiResponse<AuthResponse>>())
        } catch (e: Exception) {
            ApiResult.Error(e)
        }
    }

    override suspend fun logout(authToken: String): ApiResult<ApiResponse<AuthResponse>> {
        return try {
            val res = client.post("auth/logout") {
                header(HttpHeaders.Authorization, authToken)
            }
            ApiResult.Success(res.body<ApiResponse<AuthResponse>>())
        } catch (e: Exception) {
            ApiResult.Error(e)
        }
    }


    override suspend fun updateProfile(
        authToken: String,
        updateData: UpdateProfileRequest
    ): ApiResult<ApiResponse<AuthResponse>> {
        return try {
            val res = client.put("auth/profile") {
                header(HttpHeaders.Authorization, "Bearer $authToken")
                contentType(ContentType.Application.Json)
                setBody(updateData)
            }
            ApiResult.Success(res.body<ApiResponse<AuthResponse>>())
        } catch (e: Exception) {
            ApiResult.Error(e)
        }
    }



    override suspend fun getAllCategories(): ApiResult<List<Category>> {
        return try {
            val response = client.get("api/store/categories")
            val result = response.body<ApiResponse<List<Category>>>()
            ApiResult.Success(result.data!!)
        } catch (e: Exception) {
            ApiResult.Error(e)
        }
    }

    override suspend fun getAllProducts(): ApiResult<List<Products>> {
        return try {
            val response = client.get("api/store/products")
            val result = response.body<ApiResponse<List<Products>>>()
            ApiResult.Success(result.data!!)
        } catch (e: Exception) {
            ApiResult.Error(e)
        }
    }

    override suspend fun getProductsById(productId: String): ApiResult<Products> {
        return try {
            val response = client.get("api/store/products/product/$productId")
            val result = response.body<ApiResponse<Products>>()
            ApiResult.Success(result.data!!)
        } catch (e: Exception) {
            ApiResult.Error(e)
        }
    }


    override suspend fun getProductsByCategory(categoryId: String): ApiResult<List<Products>> {
        return try {
            val response = client.get("api/store/products/$categoryId")
            val result = response.body<ApiResponse<List<Products>>>()
            ApiResult.Success(result.data!!)
        } catch (e: Exception) {
            ApiResult.Error(e)
        }
    }


    override suspend fun addFavorite(
        authToken: String,
        request: AddFavoriteRequest,
    ): ApiResult<ApiResponse<AddFavoriteResponseData>> {
        return try {
            val res = client.post("api/store/favorite") {
                header(HttpHeaders.Authorization, authToken)
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            ApiResult.Success(res.body<ApiResponse<AddFavoriteResponseData>>())
        } catch (e: Exception) {
            ApiResult.Error(e)
        }
    }

    override suspend fun getFavoriteItems(authToken: String): ApiResult<ApiResponse<List<FavoriteItem>>> {
        return try {
            val response = client.get("api/store/favorite") {
                header(HttpHeaders.Authorization, authToken)
            }
            val result = response.body<ApiResponse<List<FavoriteItem>>>()
            ApiResult.Success(result)
        } catch (e: Exception) {
            ApiResult.Error(e)
        }
    }

    override suspend fun deleteFavorite(
        authToken: String,
        productId: String,
    ): ApiResult<ApiResponse<Unit>> {
        return try {
            val res = client.delete("api/store/favorite/$productId") {
                header(HttpHeaders.Authorization, authToken)
            }
            ApiResult.Success(res.body<ApiResponse<Unit>>())
        } catch (e: Exception) {
            ApiResult.Error(e)
        }
    }


    override suspend fun addUpdateCart(
        authToken: String,
        request: AddUpdateCartRequest,
    ): ApiResult<ApiResponse<CartItemApi>> {
        return try {
            val res = client.post("api/store/cart") {
                header(HttpHeaders.Authorization, authToken)
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            ApiResult.Success(res.body<ApiResponse<CartItemApi>>())
        } catch (e: Exception) {
            ApiResult.Error(e)
        }
    }

    override suspend fun getCartItems(authToken: String): ApiResult<ApiResponse<CartResponseData>> {
        return try {
            val response = client.get("api/store/cart") {
                header(HttpHeaders.Authorization, authToken)
            }
            val result = response.body<ApiResponse<CartResponseData>>()
            ApiResult.Success(result)
        } catch (e: Exception) {
            ApiResult.Error(e)
        }
    }

    override suspend fun deleteCartItem(
        authToken: String,
        cartItemId: String,
    ): ApiResult<ApiResponse<Void>> {
        return try {
            val res = client.delete("api/store/cart/$cartItemId") {
                header(HttpHeaders.Authorization, authToken)
            }
            ApiResult.Success(res.body<ApiResponse<Void>>())
        } catch (e: Exception) {
            ApiResult.Error(e)
        }
    }

    override suspend fun updateCartItemQuantity(
        authToken: String,
        cartItemId: String,
        request: UpdateCartQuantityRequest,
    ): ApiResult<ApiResponse<Void>> {
        return try {
            val res = client.put("api/store/cart/$cartItemId") {
                header(HttpHeaders.Authorization, authToken)
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            ApiResult.Success(res.body<ApiResponse<Void>>())
        } catch (e: Exception) {
            ApiResult.Error(e)
        }
    }

    override suspend fun applyCoupon(
        authToken: String,
        request: ApplyCouponRequest,
    ): ApiResult<ApiResponse<CartResponseData>> {
        return try {
            val res = client.post("api/store/cart/apply-coupon") {
                header(HttpHeaders.Authorization, authToken)
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            ApiResult.Success(res.body<ApiResponse<CartResponseData>>())
        } catch (e: Exception) {
            ApiResult.Error(e)
        }
    }

    override suspend fun checkout(authToken: String): ApiResult<ApiResponse<Unit>> {
        return try {
            val res = client.post("api/store/cart/checkout") {
                header(HttpHeaders.Authorization, authToken)
            }
            ApiResult.Success(res.body<ApiResponse<Unit>>())
        } catch (e: Exception) {
            ApiResult.Error(e)
        }
    }

    override suspend fun useCoupon(
        authToken: String,
        couponCode: String,
    ): ApiResult<ApiResponse<Unit>> {
        return try {
            val response = client.post("api/store/coupon/use") {
                header(HttpHeaders.Authorization, authToken)
                contentType(ContentType.Application.Json)
                setBody(mapOf("code" to couponCode))
            }

            ApiResult.Success(response.body<ApiResponse<Unit>>())
        } catch (e: Exception) {
            ApiResult.Error(e)
        }
    }

}