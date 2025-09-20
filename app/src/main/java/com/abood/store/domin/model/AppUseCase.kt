package com.abood.store.domin.model

import com.abood.store.domin.use_case.auth.ReadAppLoginUseCase
import com.abood.store.domin.use_case.auth.ReadAppUserUseCase
import com.abood.store.domin.use_case.auth.ReadAuthTokenUseCase
import com.abood.store.domin.use_case.auth.SaveAppLoginUseCase
import com.abood.store.domin.use_case.auth.SaveAppUserUseCase
import com.abood.store.domin.use_case.auth.SaveAuthTokenUseCase
import com.abood.store.domin.use_case.onboarding.ReadAppEntryUseCase
import com.abood.store.domin.use_case.onboarding.SaveAppEntryUseCase

data class AppUseCase(
    val readAppEntry: ReadAppEntryUseCase,
    val saveAppEntry: SaveAppEntryUseCase,
    val readAppLogin: ReadAppLoginUseCase,
    val saveAppLogin: SaveAppLoginUseCase,
    val saveAuthToken: SaveAuthTokenUseCase,
    val readAuthToken: ReadAuthTokenUseCase,
    val saveAuthUser: SaveAppUserUseCase,
    val readAuthUser: ReadAppUserUseCase,
)
