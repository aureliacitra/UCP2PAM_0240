package com.example.ternakku.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.util.UiState
import kotlinx.coroutines.launch

class HewanViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = HewanRepository(RetrofitClient.api)

    var listState by mutableStateOf<UiState<List<Hewan>>>(UiState.Idle)
        private set
    var query by mutableStateOf("")
    var message by mutableStateOf<String?>(null)
        private set
    var editState by mutableStateOf<UiState<Hewan>>(UiState.Idle)
        private set
    var formState by mutableStateOf<UiState<String>>(UiState.Idle)
        private set

    // Search: filter di sisi app (backend tidak punya endpoint search)
    val filtered: List<Hewan>
        get() {
            val data = when (val s = listState) {
                is UiState.Success -> s.data
                else -> emptyList()
            }
            val q = query.trim()
            return if (q.isEmpty()) data else data.filter {
                it.nama.contains(q, ignoreCase = true) || it.jenis.contains(q, ignoreCase = true)
            }
        }

    fun load(silent: Boolean = false) {
        if (!silent) listState = UiState.Loading
        viewModelScope.launch {
            listState = repo.getAll().fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat data") }
            )
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            repo.delete(id).fold(
                onSuccess = { message = it; load(silent = true) },
                onFailure = { message = it.message ?: "Gagal menghapus data" }
            )
        }
    }

    fun loadHewan(id: Int) {
        editState = UiState.Loading
        viewModelScope.launch {
            editState = repo.getById(id).fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat data") }
            )
        }
    }

    // id == -1 -> tambah, selain itu -> edit
    fun save(id: Int, nama: String, jenis: String, tanggal: String, harga: String, status: String) {
        val hargaInt = harga.trim().toIntOrNull() ?: 0
        val error = when {
            nama.isBlank() -> "Nama wajib diisi"
            jenis.isBlank() -> "Jenis wajib diisi"
            hargaInt <= 0 -> "Harga harus berupa angka lebih dari 0"
            tanggal.isNotBlank() && !Regex("""\d{4}-\d{2}-\d{2}""").matches(tanggal.trim()) ->
                "Format tanggal salah (YYYY-MM-DD)"
            else -> null
        }
        if (error != null) {
            formState = UiState.Error(error)
            return
        }

        val body = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggal.trim().ifBlank { null },
            harga = hargaInt,
            status = status
        )
        formState = UiState.Loading
        viewModelScope.launch {
            val result = if (id == -1) repo.create(body) else repo.update(id, body)
            formState = result.fold(
                onSuccess = {
                    UiState.Success(if (id == -1) "Data berhasil ditambahkan" else "Data berhasil diperbarui")
                },
                onFailure = { UiState.Error(it.message ?: "Gagal menyimpan data") }
            )
        }
    }

    fun resetForm() {
        formState = UiState.Idle
        editState = UiState.Idle
    }

    fun clearMessage() {
        message = null
    }
}