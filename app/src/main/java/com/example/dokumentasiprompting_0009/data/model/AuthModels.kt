package com.example.dokumentasiprompting_0009.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class RegisterRequest(
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class UserData(
    @SerializedName("id") val id: String,
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String? = null
)

data class LoginResponse(
    @SerializedName("message") val message: String,
    @SerializedName("token") val token: String? = null,
    @SerializedName("user") val user: UserData? = null
)

data class RegisterResponse(
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: UserData? = null
)

data class ApiErrorResponse(
    @SerializedName("message") val message: String? = null,
    @SerializedName("success") val success: Boolean? = null
)
