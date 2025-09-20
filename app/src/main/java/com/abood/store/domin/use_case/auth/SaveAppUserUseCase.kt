package com.abood.store.domin.use_case.auth

import android.util.Log
import com.abood.store.data.model.auth.UserData
import com.abood.store.domin.manger.LocalUserManger
import kotlinx.coroutines.flow.Flow

class SaveAppUserUseCase(
    private val localUserManger: LocalUserManger,
) {
    suspend operator fun invoke(user: UserData) {
        Log.d("TAG TEST SaveAppUser", "Saving user: $user")
        localUserManger.saveAuthUser(user)
    }
}
