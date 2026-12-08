package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenStore
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.TokenHolder
import com.example.ternakku.util.safeApiCall

class AuthRepository(
    private val api: ApiService,
    private val tokenStore: TokenStore
) {
    suspend fun register(username: String, email: String, password: String): Result<String> =
        safeApiCall { api.register(RegisterRequest(username, email, password)) }
            .map { it.message }

    suspend fun login(email: String, password: String): Result<String> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }
        return result.mapCatching { res ->
            val token = res.token ?: throw Exception(res.message)
            val username = res.user?.username ?: ""
            TokenHolder.token = token
            tokenStore.save(token, username)
            username
        }
    }

    // Dipanggil saat app dibuka: kalau token tersimpan, langsung dipakai
    suspend fun restoreSession(): Boolean {
        val token = tokenStore.getToken()
        TokenHolder.token = token
        return !token.isNullOrBlank()
    }

    suspend fun logout() {
        TokenHolder.token = null
        tokenStore.clear()
    }
}