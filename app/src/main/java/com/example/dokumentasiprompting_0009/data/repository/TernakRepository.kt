package com.example.dokumentasiprompting_0009.data.repository

import com.example.dokumentasiprompting_0009.data.model.ApiErrorResponse
import com.example.dokumentasiprompting_0009.data.model.Hewan
import com.example.dokumentasiprompting_0009.data.model.HewanRequest
import com.example.dokumentasiprompting_0009.data.model.LoginRequest
import com.example.dokumentasiprompting_0009.data.model.LoginResponse
import com.example.dokumentasiprompting_0009.data.model.RegisterRequest
import com.example.dokumentasiprompting_0009.data.model.RegisterResponse
import com.example.dokumentasiprompting_0009.data.network.ApiService
import com.example.dokumentasiprompting_0009.data.network.RetrofitClient
import com.google.gson.Gson
import retrofit2.Response

class TernakRepository(
    // Diambil ulang setiap kali dipakai, supaya perubahan base URL langsung berlaku
    private val apiServiceProvider: () -> ApiService = { RetrofitClient.apiService }
) {
    private val apiService: ApiService
        get() = apiServiceProvider()

    private val gson = Gson()

    private fun <T> parseError(response: Response<T>): String {
        return try {
            val errorString = response.errorBody()?.string()
            if (!errorString.isNullOrBlank()) {
                val errorObj = gson.fromJson(errorString, ApiErrorResponse::class.java)
                errorObj.message ?: "Terjadi kesalahan (Kode: ${response.code()})"
            } else {
                "Terjadi kesalahan pada server (Kode: ${response.code()})"
            }
        } catch (e: Exception) {
            "Terjadi kesalahan (Kode: ${response.code()})"
        }
    }

    private fun formatBearerToken(token: String): String {
        return if (token.startsWith("Bearer ")) token else "Bearer $token"
    }

    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal terhubung ke server. Periksa koneksi backend."))
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<RegisterResponse> {
        return try {
            val response = apiService.register(RegisterRequest(username, email, password))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal terhubung ke server. Periksa koneksi backend."))
        }
    }

    suspend fun getAllHewan(token: String): Result<List<Hewan>> {
        return try {
            val response = apiService.getAllHewan(formatBearerToken(token))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal mengambil data hewan."))
        }
    }

    suspend fun getHewanById(token: String, id: Int): Result<Hewan> {
        return try {
            val response = apiService.getHewanById(formatBearerToken(token), id)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.data != null) {
                    Result.success(body.data)
                } else {
                    Result.failure(Exception("Data hewan tidak ditemukan"))
                }
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal mengambil detail hewan."))
        }
    }

    suspend fun createHewan(token: String, request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.createHewan(formatBearerToken(token), request)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.data != null) {
                    Result.success(body.data)
                } else {
                    Result.failure(Exception(body.message))
                }
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal menambahkan data hewan."))
        }
    }

    suspend fun updateHewan(token: String, id: Int, request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.updateHewan(formatBearerToken(token), id, request)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.data != null) {
                    Result.success(body.data)
                } else {
                    Result.failure(Exception(body.message))
                }
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal memperbarui data hewan."))
        }
    }

    suspend fun deleteHewan(token: String, id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(formatBearerToken(token), id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message ?: "Data hewan berhasil dihapus")
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal menghapus data hewan."))
        }
    }
}
