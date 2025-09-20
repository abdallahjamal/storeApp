package com.abood.store.domin.use_case.auth

import android.util.Log
import com.abood.store.domin.manger.LocalUserManger

class SaveAppLoginUseCase (
    private val localUserManger: LocalUserManger,
) {
    suspend operator fun invoke(boolean: Boolean){
        Log.d("TAG TEST SaveAppLogin","SaveAppLogin invoke $boolean")
        localUserManger.saveAppLogin(boolean)
    }
}