package com.example.ternakku.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui.screen.HewanFormScreen
import com.example.ternakku.ui.screen.HewanListScreen
import com.example.ternakku.ui.screen.LoginScreen
import com.example.ternakku.ui.screen.RegisterScreen
import com.example.ternakku.viewmodel.AuthViewModel

@Composable
fun AppNavGraph(authVm: AuthViewModel = viewModel()) {

    val navController = rememberNavController()

    // Menentukan halaman awal berdasarkan status login
    var startDestination by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(authVm.isLoggedIn) {
        if (startDestination == null) {
            authVm.isLoggedIn?.let {
                startDestination = if (it) {
                    Routes.HEWAN_LIST
                } else {
                    Routes.LOGIN
                }
            }
        }
    }

    val start = startDestination

    // Menampilkan loading selama status login diperiksa
    if (start == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    NavHost(
        navController = navController,
        startDestination = start
    ) {

        // Halaman Login
        composable(Routes.LOGIN) {
            LoginScreen(
                vm = authVm,
                onLoginSuccess = {
                    navController.navigate(Routes.HEWAN_LIST) {
                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }
                    }
                },
                onRegisterClick = {
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        // Halaman Registrasi
        composable(Routes.REGISTER) {
            RegisterScreen(
                vm = authVm,
                onBack = {
                    navController.popBackStack()
                },
                onRegisterSuccess = {
                    navController.popBackStack()
                }
            )
        }

        // Halaman Daftar Hewan
        composable(Routes.HEWAN_LIST) {
            HewanListScreen(
                onAdd = {
                    navController.navigate(Routes.hewanForm())
                },
                onEdit = { id ->
                    navController.navigate(Routes.hewanForm(id))
                },
                onLogout = {
                    authVm.logout {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.HEWAN_LIST) {
                                inclusive = true
                            }
                        }
                    }
                }
            )
        }

        // Halaman Form Hewan (Tambah dan Edit)
        composable(
            route = Routes.HEWAN_FORM,
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { entry ->

            val id = entry.arguments?.getInt("id") ?: -1

            HewanFormScreen(
                id = id,
                onBack = {
                    navController.popBackStack()
                },
                onSaved = {
                    navController.popBackStack()
                }
            )
        }
    }
}