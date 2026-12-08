package com.example.dokumentasiprompting_0009.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.dokumentasiprompting_0009.ui.screen.auth.LoginScreen
import com.example.dokumentasiprompting_0009.ui.screen.auth.RegisterScreen
import com.example.dokumentasiprompting_0009.ui.screen.hewan.HewanDetailScreen
import com.example.dokumentasiprompting_0009.ui.screen.hewan.HewanFormScreen
import com.example.dokumentasiprompting_0009.ui.screen.hewan.HewanListScreen
import com.example.dokumentasiprompting_0009.ui.viewmodel.AuthViewModel
import com.example.dokumentasiprompting_0009.ui.viewmodel.HewanViewModel

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object HewanList : Screen("hewan_list")
    object HewanDetail : Screen("hewan_detail/{hewanId}") {
        fun createRoute(hewanId: Int) = "hewan_detail/$hewanId"
    }
    object HewanForm : Screen("hewan_form?hewanId={hewanId}") {
        fun createRoute(hewanId: Int? = null) = if (hewanId != null && hewanId > 0) "hewan_form?hewanId=$hewanId" else "hewan_form"
    }
}

@Composable
fun TernakNavGraph(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel,
    navController: NavHostController = rememberNavController()
) {
    val isSessionLoaded by authViewModel.isSessionLoaded.collectAsState()

    // Tunggu token dari DataStore selesai dibaca, supaya layar awal tidak salah
    if (!isSessionLoaded) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // Dihitung sekali saja: jika startDestination berubah saat login/logout,
    // NavHost akan me-reset seluruh back stack.
    val startDestination = remember {
        if (!authViewModel.authToken.value.isNullOrBlank()) Screen.HewanList.route else Screen.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToRegister = {
                    authViewModel.resetState()
                    navController.navigate(Screen.Register.route)
                },
                onLoginSuccess = {
                    navController.navigate(Screen.HewanList.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateToLogin = {
                    authViewModel.resetState()
                    if (!navController.popBackStack()) {
                        navController.navigate(Screen.Login.route)
                    }
                }
            )
        }

        composable(Screen.HewanList.route) {
            HewanListScreen(
                authViewModel = authViewModel,
                hewanViewModel = hewanViewModel,
                onNavigateToAddHewan = {
                    navController.navigate(Screen.HewanForm.createRoute())
                },
                onNavigateToEditHewan = { id ->
                    navController.navigate(Screen.HewanForm.createRoute(id))
                },
                onNavigateToDetailHewan = { id ->
                    navController.navigate(Screen.HewanDetail.createRoute(id))
                },
                onLogout = {
                    hewanViewModel.clearData()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.HewanDetail.route,
            arguments = listOf(
                navArgument("hewanId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: 0
            HewanDetailScreen(
                hewanId = hewanId,
                authViewModel = authViewModel,
                hewanViewModel = hewanViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.HewanForm.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.HewanForm.route,
            arguments = listOf(
                navArgument("hewanId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val rawId = backStackEntry.arguments?.getInt("hewanId") ?: -1
            val hewanId = if (rawId > 0) rawId else null

            HewanFormScreen(
                hewanId = hewanId,
                authViewModel = authViewModel,
                hewanViewModel = hewanViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
