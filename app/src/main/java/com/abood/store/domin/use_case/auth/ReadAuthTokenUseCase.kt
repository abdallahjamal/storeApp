package com.abood.store.domin.use_case.auth

import com.abood.store.domin.manger.LocalUserManger
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ReadAuthTokenUseCase @Inject constructor(
    private val localUserManger: LocalUserManger
) {
    operator fun invoke(): Flow<String?> {
        return localUserManger.readAuthToken()
    }
}