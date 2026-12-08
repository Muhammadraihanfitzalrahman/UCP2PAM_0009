package com.example.dokumentasiprompting_0009.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dokumentasiprompting_0009.data.model.Hewan
import com.example.dokumentasiprompting_0009.data.model.HewanRequest
import com.example.dokumentasiprompting_0009.data.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

sealed interface HewanListUiState {
    object Loading : HewanListUiState
    data class Success(val list: List<Hewan>) : HewanListUiState
    data class Error(val message: String) : HewanListUiState
}

sealed interface HewanDetailUiState {
    object Idle : HewanDetailUiState
    object Loading : HewanDetailUiState
    data class Success(val hewan: Hewan) : HewanDetailUiState
    data class Error(val message: String) : HewanDetailUiState
}

sealed interface HewanFormUiState {
    object Idle : HewanFormUiState
    object Submitting : HewanFormUiState
    data class Success(val message: String) : HewanFormUiState
    data class Error(val message: String) : HewanFormUiState
}

class HewanViewModel(
    private val repository: TernakRepository = TernakRepository()
) : ViewModel() {

    private val _listUiState = MutableStateFlow<HewanListUiState>(HewanListUiState.Loading)
    val listUiState: StateFlow<HewanListUiState> = _listUiState.asStateFlow()

    private val _detailUiState = MutableStateFlow<HewanDetailUiState>(HewanDetailUiState.Idle)
    val detailUiState: StateFlow<HewanDetailUiState> = _detailUiState.asStateFlow()

    private val _formUiState = MutableStateFlow<HewanFormUiState>(HewanFormUiState.Idle)
    val formUiState: StateFlow<HewanFormUiState> = _formUiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedStatusFilter = MutableStateFlow("Semua")
    val selectedStatusFilter: StateFlow<String> = _selectedStatusFilter.asStateFlow()

    private var rawHewanList: List<Hewan> = emptyList()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        applyFilters()
    }

    fun updateStatusFilter(status: String) {
        _selectedStatusFilter.value = status
        applyFilters()
    }

    private fun applyFilters() {
        val query = _searchQuery.value.trim().lowercase()
        val statusFilter = _selectedStatusFilter.value

        val filtered = rawHewanList.filter { hewan ->
            val matchesQuery = query.isEmpty() ||
                    hewan.nama.lowercase().contains(query) ||
                    hewan.jenis.lowercase().contains(query)

            val matchesStatus = when (statusFilter) {
                "Tersedia" -> hewan.status.equals("tersedia", ignoreCase = true)
                "Terjual" -> hewan.status.equals("terjual", ignoreCase = true)
                else -> true
            }

            matchesQuery && matchesStatus
        }
        _listUiState.value = HewanListUiState.Success(filtered)
    }

    fun loadAllHewan(token: String) {
        if (token.isBlank()) return
        viewModelScope.launch {
            _listUiState.value = HewanListUiState.Loading
            val result = repository.getAllHewan(token)
            result.onSuccess { list ->
                rawHewanList = list
                applyFilters()
            }.onFailure { exception ->
                _listUiState.value = HewanListUiState.Error(
                    exception.message ?: "Gagal memuat data katalog ternak"
                )
            }
        }
    }

    fun loadHewanDetail(token: String, id: Int) {
        if (token.isBlank()) return
        viewModelScope.launch {
            _detailUiState.value = HewanDetailUiState.Loading
            val result = repository.getHewanById(token, id)
            result.onSuccess { hewan ->
                _detailUiState.value = HewanDetailUiState.Success(hewan)
            }.onFailure { exception ->
                _detailUiState.value = HewanDetailUiState.Error(
                    exception.message ?: "Gagal memuat detail hewan"
                )
            }
        }
    }

    fun createHewan(token: String, nama: String, jenis: String, tanggalLahir: String?, hargaString: String, status: String) {
        if (nama.isBlank() || jenis.isBlank() || hargaString.isBlank()) {
            _formUiState.value = HewanFormUiState.Error("Nama, Jenis, dan Harga wajib diisi")
            return
        }

        val harga = hargaString.toIntOrNull()
        if (harga == null || harga <= 0) {
            _formUiState.value = HewanFormUiState.Error("Harga harus berupa angka positif yang valid")
            return
        }

        val formattedDate = if (tanggalLahir.isNullOrBlank()) null else tanggalLahir.trim()
        if (formattedDate != null && !isValidDate(formattedDate)) {
            _formUiState.value = HewanFormUiState.Error("Tanggal lahir harus berformat YYYY-MM-DD dan tanggal yang valid")
            return
        }
        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = formattedDate,
            harga = harga,
            status = status.lowercase()
        )

        viewModelScope.launch {
            _formUiState.value = HewanFormUiState.Submitting
            val result = repository.createHewan(token, request)
            result.onSuccess {
                _formUiState.value = HewanFormUiState.Success("Berhasil menambahkan data hewan baru!")
                loadAllHewan(token)
            }.onFailure { exception ->
                _formUiState.value = HewanFormUiState.Error(exception.message ?: "Gagal menambah data hewan")
            }
        }
    }

    fun updateHewan(token: String, id: Int, nama: String, jenis: String, tanggalLahir: String?, hargaString: String, status: String) {
        if (nama.isBlank() || jenis.isBlank() || hargaString.isBlank()) {
            _formUiState.value = HewanFormUiState.Error("Nama, Jenis, dan Harga wajib diisi")
            return
        }

        val harga = hargaString.toIntOrNull()
        if (harga == null || harga <= 0) {
            _formUiState.value = HewanFormUiState.Error("Harga harus berupa angka positif yang valid")
            return
        }

        val formattedDate = if (tanggalLahir.isNullOrBlank()) null else tanggalLahir.trim()
        if (formattedDate != null && !isValidDate(formattedDate)) {
            _formUiState.value = HewanFormUiState.Error("Tanggal lahir harus berformat YYYY-MM-DD dan tanggal yang valid")
            return
        }
        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = formattedDate,
            harga = harga,
            status = status.lowercase()
        )

        viewModelScope.launch {
            _formUiState.value = HewanFormUiState.Submitting
            val result = repository.updateHewan(token, id, request)
            result.onSuccess { hewan ->
                _formUiState.value = HewanFormUiState.Success("Berhasil memperbarui data hewan!")
                _detailUiState.value = HewanDetailUiState.Success(hewan)
                loadAllHewan(token)
            }.onFailure { exception ->
                _formUiState.value = HewanFormUiState.Error(exception.message ?: "Gagal memperbarui data hewan")
            }
        }
    }

    fun deleteHewan(
        token: String,
        id: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.deleteHewan(token, id)
            result.onSuccess {
                loadAllHewan(token)
                onSuccess()
            }.onFailure { exception ->
                onError(exception.message ?: "Gagal menghapus data hewan")
            }
        }
    }

    /** Dipanggil saat logout agar data akun sebelumnya tidak tampil ke akun berikutnya. */
    fun clearData() {
        rawHewanList = emptyList()
        _searchQuery.value = ""
        _selectedStatusFilter.value = "Semua"
        _listUiState.value = HewanListUiState.Loading
        _detailUiState.value = HewanDetailUiState.Idle
        _formUiState.value = HewanFormUiState.Idle
    }

    private fun isValidDate(date: String): Boolean {
        if (!Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}").matches(date)) return false
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            format.parse(date) != null
        } catch (e: ParseException) {
            false
        }
    }

    fun resetFormState() {
        _formUiState.value = HewanFormUiState.Idle
    }

    fun resetDetailState() {
        _detailUiState.value = HewanDetailUiState.Idle
    }
}
