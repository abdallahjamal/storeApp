package com.abood.store.domin.manger

import com.abood.store.data.model.auth.UserData
import kotlinx.coroutines.flow.Flow

interface LocalUserManger {

    suspend fun saveAppEntry()

    fun readAppEntry(): Flow<Boolean>


    suspend fun saveAppLogin(isLogin: Boolean)

    fun readAppLogin(): Flow<Boolean>


    suspend fun saveAuthToken(token: String)

    fun readAuthToken(): Flow<String?>


    suspend fun saveAuthUser(user: UserData)

    fun readAuthUser(): Flow<UserData?>

}