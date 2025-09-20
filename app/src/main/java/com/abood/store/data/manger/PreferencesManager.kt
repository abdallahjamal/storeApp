package com.abood.store.data.manger

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.abood.store.data.model.auth.UserData
import com.abood.store.domin.manger.LocalUserManger
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


class PreferencesManagerImpl(private val context: Context) : LocalUserManger{

    override suspend fun saveAppEntry() {
        context.dataStore.edit { settings ->
            settings[PreferencesKeys.APP_ENTRY] = true
        }
    }

    override fun readAppEntry(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[PreferencesKeys.APP_ENTRY] ?: false
        }
    }

    override suspend fun saveAppLogin(isLogin: Boolean) {
        context.dataStore.edit { setting ->
            setting[PreferencesKeys.APP_ENTRY_Login] = isLogin
        }
    }

    override fun readAppLogin(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[PreferencesKeys.APP_ENTRY_Login] ?: false
        }
    }

    override suspend fun saveAuthToken(token: String) {
        context.dataStore.edit { settings ->
            settings[PreferencesKeys.AUTH_TOKEN] = token
        }
    }

    override fun readAuthToken(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            val token = preferences[PreferencesKeys.AUTH_TOKEN]
            token
        }
    }

    override suspend fun saveAuthUser(user: UserData) {
        val userJson = Gson().toJson(user)
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.APP_USER_INFO] = userJson
        }
    }

    override fun readAuthUser(): Flow<UserData?> {
        return context.dataStore.data
            .map { preferences ->
                preferences[PreferencesKeys.APP_USER_INFO]?.let { userJson ->
                    Gson().fromJson(userJson, UserData::class.java)
                }
            }
    }

}

private  val  Context.dataStore : DataStore<Preferences> by preferencesDataStore(name = "userSettings")
