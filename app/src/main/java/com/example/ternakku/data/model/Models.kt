package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(val email: String, val password: String)

data class UserInfo(val id: String, val username: String)
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginResponse(
    val message: String,
    val token: String?,
    val user: UserInfo?
)

data class Hewan(
    val id: Int = 0,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<Hewan> = emptyList()
)

data class HewanResponse(
    val success: Boolean,
    val message: String,
    val data: Hewan? = null
)

data class MessageResponse(
    val success: Boolean = false,
    val message: String = ""
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)