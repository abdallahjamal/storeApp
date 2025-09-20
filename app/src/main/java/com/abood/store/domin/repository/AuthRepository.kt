package com.abood.store.domin.repository

import com.abood.store.data.model.auth.AuthResponse
import com.abood.store.data.model.auth.UpdateProfileRequest
import com.abood.store.data.model.auth.UserData
import com.abood.store.data.model.common.ApiResponse
import com.abood.store.utils.ApiResult

interface AuthRepository {
    suspend fun login(userData: UserData): ApiResult<ApiResponse<AuthResponse>>
    suspend fun signup(userData: UserData): ApiResult<ApiResponse<AuthResponse>>
    suspend fun logout(authToken: String): ApiResult<ApiResponse<AuthResponse>>
    suspend fun updateProfile(authToken: String, updateData: UpdateProfileRequest): ApiResult<ApiResponse<AuthResponse>>
}