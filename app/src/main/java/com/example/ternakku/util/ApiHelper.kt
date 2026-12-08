package com.example.ternakku.util

import com.google.gson.JsonParser
import retrofit2.Response

suspend fun <T> safeApiCall(block: suspend () -> Response<T>): Result<T> {
    return try {
        val response = block()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body)
        } else {
            Result.failure(Exception(parseError(response)))
        }
    } catch (e: java.io.IOException) {
        Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi dan pastikan backend menyala."))
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
    }
}

private fun parseError(response: Response<*>): String {
    val raw = try { response.errorBody()?.string() } catch (e: Exception) { null }
    try {
        val json = JsonParser.parseString(raw).asJsonObject

        // Format error biasa: {"message": "..."}
        val message = json.get("message")
        if (message != null && message.isJsonPrimitive && message.asString.isNotBlank()) {
            return message.asString
        }

        // Format error validasi: {"errors": [{"msg": "..."}]}
        val errors = json.getAsJsonArray("errors")
        if (errors != null && errors.size() > 0) {
            val msg = errors[0].asJsonObject.get("msg")?.asString
            if (!msg.isNullOrBlank()) return msg
        }
    } catch (e: Exception) {
        // abaikan, pakai pesan default di bawah
    }
    return "Terjadi kesalahan (kode ${response.code()})"
}