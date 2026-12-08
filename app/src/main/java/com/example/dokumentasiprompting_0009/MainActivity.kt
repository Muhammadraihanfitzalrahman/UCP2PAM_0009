package com.example.dokumentasiprompting_0009

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dokumentasiprompting_0009.ui.navigation.TernakNavGraph
import com.example.dokumentasiprompting_0009.ui.theme.DokumentasiPrompting_0009Theme
import com.example.dokumentasiprompting_0009.ui.viewmodel.AuthViewModel
import com.example.dokumentasiprompting_0009.ui.viewmodel.HewanViewModel

class MainActivity : ComponentActivity() {

    private val localNetworkPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                Toast.makeText(
                    this,
                    "Izin jaringan lokal ditolak. Aplikasi tidak bisa terhubung ke backend.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    // Android 17 (API 37) memblokir akses ke jaringan lokal (mis. 10.0.2.2) tanpa izin ini
    private fun requestLocalNetworkPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 37 &&
            ContextCompat.checkSelfPermission(this, PERMISSION_LOCAL_NETWORK) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            localNetworkPermissionLauncher.launch(PERMISSION_LOCAL_NETWORK)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestLocalNetworkPermissionIfNeeded()
        enableEdgeToEdge()
        setContent {
            DokumentasiPrompting_0009Theme {
                val authViewModel: AuthViewModel = viewModel()
                val hewanViewModel: HewanViewModel = viewModel()
                TernakNavGraph(
                    authViewModel = authViewModel,
                    hewanViewModel = hewanViewModel
                )
            }
        }
    }

    private companion object {
        const val PERMISSION_LOCAL_NETWORK = "android.permission.ACCESS_LOCAL_NETWORK"
    }
}
