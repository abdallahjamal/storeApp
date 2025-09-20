package com.abood.store.domin.use_case.authLS

import com.abood.store.data.model.auth.AuthResponse
import com.abood.store.data.model.auth.UserData
import com.abood.store.data.model.common.ApiResponse
import com.abood.store.domin.repository.AuthRepository
import com.abood.store.utils.ApiResult
import javax.inject.Inject

class SignUpUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(
            userData: UserData
    ): ApiResult<ApiResponse<AuthResponse>> {
        return repository.signup(userData)
    }
}