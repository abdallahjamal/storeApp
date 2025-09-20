package com.abood.store.domin.use_case.onboarding

import android.util.Log
import com.abood.store.domin.manger.LocalUserManger
import kotlinx.coroutines.flow.Flow

class ReadAppEntryUseCase(
    private val localUserManger: LocalUserManger,
) {

    operator fun invoke(): Flow<Boolean> {
        Log.d("TAG TEST ReadAppEntry", "ReadAppEntry invoke")
        return localUserManger.readAppEntry()
    }
}