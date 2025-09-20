package com.abood.store.domin.use_case.auth

import com.abood.store.domin.manger.LocalUserManger
import javax.inject.Inject

class SaveAuthTokenUseCase @Inject constructor(
    private val localUserManger: LocalUserManger
) {
    suspend operator fun invoke(token: String) {
        localUserManger.saveAuthToken(token)
    }
}