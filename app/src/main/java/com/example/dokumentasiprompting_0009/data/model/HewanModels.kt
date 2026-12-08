package com.example.dokumentasiprompting_0009.data.model

import com.google.gson.annotations.SerializedName

data class Hewan(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("nama") val nama: String,
    @SerializedName("jenis") val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    @SerializedName("harga") val harga: Int,
    @SerializedName("status") val status: String = "tersedia",
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null
)

data class HewanListResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: List<Hewan> = emptyList()
)

data class HewanSingleResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: Hewan? = null
)

data class HewanRequest(
    @SerializedName("nama") val nama: String,
    @SerializedName("jenis") val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    @SerializedName("harga") val harga: Int,
    @SerializedName("status") val status: String
)

data class CommonResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null
)
