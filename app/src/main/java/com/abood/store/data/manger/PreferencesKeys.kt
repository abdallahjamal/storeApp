package com.abood.store.data.manger

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object PreferencesKeys {
    val APP_ENTRY = booleanPreferencesKey(name = "appEntry")
    val APP_ENTRY_Login = booleanPreferencesKey("app_login")
    val APP_USER_INFO = stringPreferencesKey("app_user")
    val AUTH_TOKEN = stringPreferencesKey("auth_token")
}