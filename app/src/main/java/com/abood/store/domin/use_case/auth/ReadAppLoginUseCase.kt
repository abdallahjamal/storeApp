package com.abood.store.domin.use_case.auth

import android.util.Log
import com.abood.store.domin.manger.LocalUserManger
import kotlinx.coroutines.flow.Flow

class ReadAppLoginUseCase (
    private val localUserManger: LocalUserManger,
) {
    operator fun invoke(): Flow<Boolean> {
        return localUserManger.readAppLogin()
    }
}