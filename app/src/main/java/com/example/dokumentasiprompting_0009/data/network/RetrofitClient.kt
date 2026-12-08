package com.example.dokumentasiprompting_0009.data.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object










RetrofitClient {
    @Volatile
    private var baseUrl: String = "http://10.0.2.2:3000/api/v1/"

    fun setCustomBaseUrl(url: String) {
        var formatted = url.trim()
        if (formatted.isNotBlank()) {
            if (!formatted.endsWith("/")) {
                formatted += "/"
            }
            if (!formatted.contains("api/v1")) {
                formatted += "api/v1/"
            }
            if (formatted != baseUrl) {
                baseUrl = formatted
                apiServiceInstance = null
            }
        }
    }

    fun getBaseUrl(): String = baseUrl

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var apiServiceInstance: ApiService? = null

    val apiService: ApiService
        get() = apiServiceInstance ?: synchronized(this) {
            apiServiceInstance ?: Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
                .also { apiServiceInstance = it }
        }
}
