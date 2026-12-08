package com.example.dokumentasiprompting_0009.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dokumentasiprompting_0009.data.network.RetrofitClient
import com.example.dokumentasiprompting_0009.data.preferences.UserPreferences
import com.example.dokumentasiprompting_0009.data.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class Success(val message: String) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val userPreferences = UserPreferences(application)
    private val repository = TernakRepository()

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _authToken = MutableStateFlow<String?>(null)
    val authToken: StateFlow<String?> = _authToken.asStateFlow()

    // false sampai token tersimpan selesai dibaca dari DataStore
    private val _isSessionLoaded = MutableStateFlow(false)
    val isSessionLoaded: StateFlow<Boolean> = _isSessionLoaded.asStateFlow()

    private val _username = MutableStateFlow<String?>(null)
    val username: StateFlow<String?> = _username.asStateFlow()

    private val _baseUrl = MutableStateFlow(RetrofitClient.getBaseUrl())
    val baseUrl: StateFlow<String> = _baseUrl.asStateFlow()

    init {
        viewModelScope.launch {
            userPreferences.baseUrlFlow.collectLatest { customUrl ->
                if (!customUrl.isNullOrBlank()) {
                    RetrofitClient.setCustomBaseUrl(customUrl)
                    _baseUrl.value = RetrofitClient.getBaseUrl()
                }
            }
        }
        viewModelScope.launch {
            userPreferences.authTokenFlow.collectLatest { token ->
                _authToken.value = token
                _isSessionLoaded.value = true
            }
        }
        viewModelScope.launch {
            userPreferences.usernameFlow.collectLatest { user ->
                _username.value = user
            }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Email dan password wajib diisi")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = repository.login(email.trim(), password)
            result.onSuccess { response ->
                val token = response.token
                if (token.isNullOrBlank()) {
                    _uiState.value = AuthUiState.Error("Login gagal: server tidak mengirimkan token")
                    return@onSuccess
                }
                val username = response.user?.username ?: email.substringBefore("@")
                val userId = response.user?.id ?: ""
                userPreferences.saveSession(token, username, userId)
                _uiState.value = AuthUiState.Success(response.message)
            }.onFailure { exception ->
                _uiState.value = AuthUiState.Error(exception.message ?: "Login gagal")
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Semua kolom wajib diisi")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = repository.register(username.trim(), email.trim(), password)
            result.onSuccess { response ->
                _uiState.value = AuthUiState.Success(response.message)
            }.onFailure { exception ->
                _uiState.value = AuthUiState.Error(exception.message ?: "Registrasi gagal")
            }
        }
    }

    fun saveCustomBaseUrl(url: String) {
        viewModelScope.launch {
            userPreferences.saveBaseUrl(url)
            RetrofitClient.setCustomBaseUrl(url)
            _baseUrl.value = RetrofitClient.getBaseUrl()
        }
    }

    fun logout() {
        viewModelScope.launch {
            userPreferences.clearSession()
            _uiState.value = AuthUiState.Idle
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}
