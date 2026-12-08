package com.example.dokumentasiprompting_0009.ui.screen.hewan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dokumentasiprompting_0009.ui.viewmodel.AuthViewModel
import com.example.dokumentasiprompting_0009.ui.viewmodel.HewanDetailUiState
import com.example.dokumentasiprompting_0009.ui.viewmodel.HewanFormUiState
import com.example.dokumentasiprompting_0009.ui.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    hewanId: Int? = null,
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel,
    onNavigateBack: () -> Unit
) {
    val authToken by authViewModel.authToken.collectAsState()
    val formState by hewanViewModel.formUiState.collectAsState()
    val detailState by hewanViewModel.detailUiState.collectAsState()

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }

    val isEditMode = hewanId != null && hewanId > 0

    // Load initial data if editing
    LaunchedEffect(hewanId, authToken) {
        hewanViewModel.resetFormState()
        if (isEditMode) {
            authToken?.let { token ->
                if (token.isNotBlank()) {
                    hewanViewModel.loadHewanDetail(token, hewanId)
                }
            }
        }
    }

    LaunchedEffect(detailState) {
        val state = detailState
        // Hanya isi form dari data hewan yang sedang diedit (bukan sisa detail sebelumnya)
        if (isEditMode && state is HewanDetailUiState.Success && state.hewan.id == hewanId) {
            val hewan = state.hewan
            nama = hewan.nama
            jenis = hewan.jenis
            // Backend bisa mengirim format ISO (2023-05-20T00:00:00.000Z), ambil bagian tanggal saja
            tanggalLahir = hewan.tanggalLahir?.take(10) ?: ""
            harga = hewan.harga.toString()
            status = hewan.status.lowercase()
        }
    }

    // Handle Form Submit Success
    LaunchedEffect(formState) {
        if (formState is HewanFormUiState.Success) {
            hewanViewModel.resetFormState()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Edit Data Ternak" else "Tambah Ternak Baru",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Formulir Data Hewan Ternak",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Nama Hewan
                        OutlinedTextField(
                            value = nama,
                            onValueChange = { nama = it },
                            label = { Text("Nama Hewan") },
                            placeholder = { Text("Contoh: Sapi Angus A1") },
                            leadingIcon = { Icon(Icons.Default.Pets, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Jenis Hewan
                        OutlinedTextField(
                            value = jenis,
                            onValueChange = { jenis = it },
                            label = { Text("Jenis Hewan") },
                            placeholder = { Text("Contoh: Sapi / Kambing / Ayam") },
                            leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Species suggestions chips
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            listOf("Sapi", "Kambing", "Domba", "Ayam", "Bebek").forEach { species ->
                                FilterChip(
                                    selected = jenis.equals(species, ignoreCase = true),
                                    onClick = { jenis = species },
                                    label = { Text(species, fontSize = 11.sp) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Harga (Rp)
                        OutlinedTextField(
                            value = harga,
                            onValueChange = { harga = it.filter { char -> char.isDigit() } },
                            label = { Text("Harga (Rp)") },
                            placeholder = { Text("Contoh: 15000000") },
                            leadingIcon = { Icon(Icons.Default.MonetizationOn, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Tanggal Lahir (YYYY-MM-DD)
                        OutlinedTextField(
                            value = tanggalLahir,
                            onValueChange = { tanggalLahir = it },
                            label = { Text("Tanggal Lahir (Format: YYYY-MM-DD)") },
                            placeholder = { Text("2023-05-20") },
                            leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Status Selection (Tersedia vs Terjual)
                        Text(
                            text = "Status Hewan:",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = status.equals("tersedia", ignoreCase = true),
                                    onClick = { status = "tersedia" }
                                )
                                Text("Tersedia", fontSize = 14.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = status.equals("terjual", ignoreCase = true),
                                    onClick = { status = "terjual" }
                                )
                                Text("Terjual", fontSize = 14.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Form Error Display
                        if (formState is HewanFormUiState.Error) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp)
                            ) {
                                Text(
                                    text = (formState as HewanFormUiState.Error).message,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(12.dp),
                                    fontSize = 14.sp
                                )
                            }
                        }

                        // Submit Button
                        Button(
                            onClick = {
                                authToken?.let { token ->
                                    if (isEditMode && hewanId != null) {
                                        hewanViewModel.updateHewan(
                                            token = token,
                                            id = hewanId,
                                            nama = nama,
                                            jenis = jenis,
                                            tanggalLahir = tanggalLahir,
                                            hargaString = harga,
                                            status = status
                                        )
                                    } else {
                                        hewanViewModel.createHewan(
                                            token = token,
                                            nama = nama,
                                            jenis = jenis,
                                            tanggalLahir = tanggalLahir,
                                            hargaString = harga,
                                            status = status
                                        )
                                    }
                                }
                            },
                            enabled = formState !is HewanFormUiState.Submitting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (formState is HewanFormUiState.Submitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Menyimpan...")
                            } else {
                                Text(
                                    text = if (isEditMode) "Simpan Perubahan" else "Tambah Data Ternak",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
