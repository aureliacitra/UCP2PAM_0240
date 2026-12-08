package com.example.ternakku.data.repository

import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.util.safeApiCall

class HewanRepository(private val api: ApiService) {

    suspend fun getAll(): Result<List<Hewan>> =
        safeApiCall { api.getHewan() }.map { it.data }

    suspend fun getById(id: Int): Result<Hewan> =
        safeApiCall { api.getHewanById(id) }.mapCatching {
            it.data ?: throw Exception("Data tidak ditemukan")
        }

    suspend fun create(body: HewanRequest): Result<Hewan> =
        safeApiCall { api.createHewan(body) }.mapCatching {
            it.data ?: throw Exception(it.message)
        }

    suspend fun update(id: Int, body: HewanRequest): Result<Hewan> =
        safeApiCall { api.updateHewan(id, body) }.mapCatching {
            it.data ?: throw Exception(it.message)
        }

    suspend fun delete(id: Int): Result<String> =
        safeApiCall { api.deleteHewan(id) }.map { it.message }
}