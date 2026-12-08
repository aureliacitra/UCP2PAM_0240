package com.example.ternakku.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "ternakku_prefs")

class TokenStore(private val context: Context) {

    private val tokenKey = stringPreferencesKey("jwt_token")
    private val usernameKey = stringPreferencesKey("username")

    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[tokenKey] }
    val usernameFlow: Flow<String?> = context.dataStore.data.map { it[usernameKey] }

    suspend fun save(token: String, username: String) {
        context.dataStore.edit {
            it[tokenKey] = token
            it[usernameKey] = username
        }
    }

    suspend fun getToken(): String? = context.dataStore.data.first()[tokenKey]

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}