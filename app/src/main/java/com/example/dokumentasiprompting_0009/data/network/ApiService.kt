package com.example.dokumentasiprompting_0009.data.network

import com.example.dokumentasiprompting_0009.data.model.CommonResponse
import com.example.dokumentasiprompting_0009.data.model.HewanListResponse
import com.example.dokumentasiprompting_0009.data.model.HewanRequest
import com.example.dokumentasiprompting_0009.data.model.HewanSingleResponse
import com.example.dokumentasiprompting_0009.data.model.LoginRequest
import com.example.dokumentasiprompting_0009.data.model.LoginResponse
import com.example.dokumentasiprompting_0009.data.model.RegisterRequest
import com.example.dokumentasiprompting_0009.data.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @POST("auth/login")
    suspend fun login(
        @Body body: LoginRequest
    ): Response<LoginResponse>

    @POST("auth/register")
    suspend fun register(
        @Body body: RegisterRequest
    ): Response<RegisterResponse>

    @GET("hewan")
    suspend fun getAllHewan(
        @Header("Authorization") token: String
    ): Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getHewanById(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<HewanSingleResponse>

    @POST("hewan")
    suspend fun createHewan(
        @Header("Authorization") token: String,
        @Body body: HewanRequest
    ): Response<HewanSingleResponse>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body body: HewanRequest
    ): Response<HewanSingleResponse>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<CommonResponse>
}
