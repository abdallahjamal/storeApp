package com.abood.store.data.repository

import com.abood.store.data.api.AuthApiService
import com.abood.store.data.model.common.ApiResponse
import com.abood.store.data.model.auth.AuthResponse
import com.abood.store.data.model.auth.UpdateProfileRequest
import com.abood.store.data.model.auth.UserData
import com.abood.store.domin.repository.AuthRepository
import com.abood.store.utils.ApiResult
import javax.inject.Inject


class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApiService,
) : AuthRepository {


    override suspend fun login(
       userData: UserData
    ): ApiResult<ApiResponse<AuthResponse>> {
        return api.login(userData)
    }

    override suspend fun signup(
       userData: UserData
    ): ApiResult<ApiResponse<AuthResponse>> {
        return api.signup(userData)
    }

    override suspend fun logout(authToken: String): ApiResult<ApiResponse<AuthResponse>> {
        return api.logout(authToken)
    }

    override suspend fun updateProfile(
        authToken: String,
        updateData: UpdateProfileRequest,
    ): ApiResult<ApiResponse<AuthResponse>> {
        return api.updateProfile(authToken, updateData)
    }


}
