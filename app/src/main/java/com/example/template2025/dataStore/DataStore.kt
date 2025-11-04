package com.example.template2025.dataStore

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private const val DATASTORE_NAME = "app_prefs"
val Context.dataStore by preferencesDataStore(name = DATASTORE_NAME)


    val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    val APP_JWT = stringPreferencesKey("app_jwt")


class AppDataStore(private val context: Context) {


    suspend fun isLoggedIn(): Boolean {
        val prefs = context.dataStore.data.first()
        return prefs[IS_LOGGED_IN] ?: false
    }


    suspend fun loadJwt(): String? {
        val prefs = context.dataStore.data.first()
        return prefs[APP_JWT]
    }

    suspend fun clearJwt() {
        context.dataStore.edit { prefs ->
            prefs.remove(APP_JWT)
        }
    }

    suspend fun saveJwt(token: String) {
        context.dataStore.edit { prefs ->
            prefs[APP_JWT] = token
        }
    }

    suspend fun setLoggedIn(value: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[IS_LOGGED_IN] = value
        }
    }
}