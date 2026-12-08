package com.example.ternakku.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.local.TokenStore
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.util.UiState
import kotlinx.coroutines.launch

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = AuthRepository(RetrofitClient.api, TokenStore(app))

    var loginState by mutableStateOf<UiState<String>>(UiState.Idle)
        private set

    var registerState by mutableStateOf<UiState<String>>(UiState.Idle)
        private set

    // null = masih mengecek token tersimpan, true = sudah login, false = belum
    var isLoggedIn by mutableStateOf<Boolean?>(null)
        private set

    init {
        viewModelScope.launch { isLoggedIn = repo.restoreSession() }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            loginState = UiState.Error("Email dan password wajib diisi")
            return
        }
        loginState = UiState.Loading
        viewModelScope.launch {
            loginState = repo.login(email.trim(), password).fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Login gagal") }
            )
            if (loginState is UiState.Success) isLoggedIn = true
        }
    }

    fun register(username: String, email: String, password: String, confirm: String) {
        val error = when {
            username.isBlank() || email.isBlank() || password.isBlank() -> "Semua kolom wajib diisi"
            username.trim().length < 3 -> "Username minimal 3 karakter"
            username.trim().any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            password.length < 8 -> "Password minimal 8 karakter"
            password != confirm -> "Konfirmasi password tidak sama"
            else -> null
        }
        if (error != null) {
            registerState = UiState.Error(error)
            return
        }
        registerState = UiState.Loading
        viewModelScope.launch {
            registerState = repo.register(username.trim(), email.trim(), password).fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Registrasi gagal") }
            )
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.logout()
            isLoggedIn = false
            loginState = UiState.Idle
            onDone()
        }
    }

    fun resetState() {
        loginState = UiState.Idle
    }

    fun resetRegister() {
        registerState = UiState.Idle
    }
}