package com.abood.store.domin.use_case.auth

import android.util.Log
import com.abood.store.data.model.auth.UserData
import com.abood.store.domin.manger.LocalUserManger
import kotlinx.coroutines.flow.Flow

class ReadAppUserUseCase(
    private val localUserManger: LocalUserManger,
) {
    operator fun invoke(): Flow<UserData?> {
        return localUserManger.readAuthUser()
    }
}
