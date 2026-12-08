package com.example.dokumentasiprompting_0009.ui.screen.hewan

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dokumentasiprompting_0009.data.model.Hewan
import com.example.dokumentasiprompting_0009.ui.viewmodel.AuthViewModel
import com.example.dokumentasiprompting_0009.ui.viewmodel.HewanDetailUiState
import com.example.dokumentasiprompting_0009.ui.viewmodel.HewanViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanDetailScreen(
    hewanId: Int,
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit
) {
    val authToken by authViewModel.authToken.collectAsState()
    val detailUiState by hewanViewModel.detailUiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(hewanId, authToken) {
        authToken?.let { token ->
            if (token.isNotBlank()) {
                hewanViewModel.loadHewanDetail(token, hewanId)
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Hewan") },
            text = { Text("Apakah Anda yakin ingin menghapus hewan ini?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        authToken?.let { token ->
                            hewanViewModel.deleteHewan(
                                token = token,
                                id = hewanId,
                                onSuccess = { onNavigateBack() },
                                onError = { message ->
                                    scope.launch { snackbarHostState.showSnackbar(message) }
                                }
                            )
                        }
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Detail Data Ternak", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigateToEdit(hewanId) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val shownState = detailUiState.let {
                if (it is HewanDetailUiState.Success && it.hewan.id != hewanId) HewanDetailUiState.Loading else it
            }
            when (val state = shownState) {
                is HewanDetailUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is HewanDetailUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Gagal memuat detail hewan",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = state.message)
                        }
                    }
                }

                is HewanDetailUiState.Success -> {
                    val hewan = state.hewan
                    val isTersedia = hewan.status.equals("tersedia", ignoreCase = true)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Main Header Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Default.Pets,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(
                                        text = hewan.nama,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isTersedia) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                                    ) {
                                        Text(
                                            text = if (isTersedia) "Status: Tersedia" else "Status: Terjual",
                                            color = if (isTersedia) Color(0xFF2E7D32) else Color(0xFFC62828),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Detail Info Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "Informasi Spesifikasi",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                DetailRowItem(
                                    icon = Icons.Default.Category,
                                    label = "Jenis Ternak",
                                    value = hewan.jenis
                                )
                                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                                DetailRowItem(
                                    icon = Icons.Default.MonetizationOn,
                                    label = "Harga Jual",
                                    value = formatRupiah(hewan.harga),
                                    valueColor = MaterialTheme.colorScheme.primary
                                )
                                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                                DetailRowItem(
                                    icon = Icons.Default.CalendarToday,
                                    label = "Tanggal Lahir",
                                    value = formatTanggalIndonesia(hewan.tanggalLahir) ?: "Tidak dicantumkan"
                                )
                                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                                DetailRowItem(
                                    icon = Icons.Default.Cake,
                                    label = "Umur",
                                    value = hitungUmur(hewan.tanggalLahir) ?: "Tidak diketahui"
                                )
                                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                                DetailRowItem(
                                    icon = Icons.Default.Sell,
                                    label = "Status",
                                    value = if (isTersedia) "Tersedia" else "Terjual",
                                    valueColor = if (isTersedia) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                                DetailRowItem(
                                    icon = Icons.Default.Info,
                                    label = "ID Ternak",
                                    value = "#${hewan.id}"
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Riwayat Data Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "Riwayat Data",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                DetailRowItem(
                                    icon = Icons.Default.AddCircle,
                                    label = "Dicatat Pada",
                                    value = formatTanggalIndonesia(hewan.createdAt, withTime = true) ?: "-"
                                )
                                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                                DetailRowItem(
                                    icon = Icons.Default.Update,
                                    label = "Terakhir Diubah",
                                    value = formatTanggalIndonesia(hewan.updatedAt, withTime = true) ?: "-"
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Bottom Actions
                        Button(
                            onClick = { onNavigateToEdit(hewan.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Edit Data Ternak")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Hapus Data Ternak")
                        }
                    }
                }

                else -> {}
            }
        }
    }
}

@Composable
fun DetailRowItem(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

private val NAMA_BULAN = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)

/** Parse "YYYY-MM-DD" atau "YYYY-MM-DD HH:mm:ss" (format dari backend) menjadi Calendar. */
private fun parseTanggal(raw: String?): Calendar? {
    if (raw.isNullOrBlank()) return null
    val match = Regex("""^(\d{4})-(\d{2})-(\d{2})(?:[ T](\d{2}):(\d{2}))?""").find(raw.trim()) ?: return null
    val g = match.groupValues
    val bulan = g[2].toInt()
    if (bulan !in 1..12) return null
    return Calendar.getInstance().apply {
        clear()
        set(g[1].toInt(), bulan - 1, g[3].toInt(),
            g[4].ifEmpty { "0" }.toInt(), g[5].ifEmpty { "0" }.toInt())
    }
}

/** Contoh: "15 Maret 2024" atau "15 Maret 2024, 08:30". */
fun formatTanggalIndonesia(raw: String?, withTime: Boolean = false): String? {
    val cal = parseTanggal(raw) ?: return null
    val tanggal = "${cal.get(Calendar.DAY_OF_MONTH)} ${NAMA_BULAN[cal.get(Calendar.MONTH)]} ${cal.get(Calendar.YEAR)}"
    if (!withTime) return tanggal
    return "%s, %02d:%02d".format(tanggal, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
}

/** Umur dari tanggal lahir sampai hari ini, contoh: "2 tahun 3 bulan" atau "12 hari". */
fun hitungUmur(tanggalLahir: String?): String? {
    val lahir = parseTanggal(tanggalLahir) ?: return null
    val now = Calendar.getInstance()
    if (lahir.after(now)) return "Belum lahir"

    var tahun = now.get(Calendar.YEAR) - lahir.get(Calendar.YEAR)
    var bulan = now.get(Calendar.MONTH) - lahir.get(Calendar.MONTH)
    if (now.get(Calendar.DAY_OF_MONTH) < lahir.get(Calendar.DAY_OF_MONTH)) bulan--
    if (bulan < 0) {
        tahun--
        bulan += 12
    }

    return when {
        tahun > 0 && bulan > 0 -> "$tahun tahun $bulan bulan"
        tahun > 0 -> "$tahun tahun"
        bulan > 0 -> "$bulan bulan"
        else -> {
            val hari = ((now.timeInMillis - lahir.timeInMillis) / (24L * 60 * 60 * 1000)).toInt()
            if (hari <= 0) "Lahir hari ini" else "$hari hari"
        }
    }
}
