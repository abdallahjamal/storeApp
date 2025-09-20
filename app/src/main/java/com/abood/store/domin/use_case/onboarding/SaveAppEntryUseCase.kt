package com.abood.store.domin.use_case.onboarding

import android.util.Log
import com.abood.store.domin.manger.LocalUserManger

class SaveAppEntryUseCase(
    private val localUserManger: LocalUserManger,
) {

    suspend operator fun invoke() {
        Log.d("TAG TEST SaveAppEntry", "SaveAppEntry invoke")
        localUserManger.saveAppEntry()
    }
}
