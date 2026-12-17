package com.example.appmcmovilcare_gruporomero

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.appmcmovilcare_gruporomero.navigation.Screen
import com.example.appmcmovilcare_gruporomero.ui.screens.HomeScreenCompacta
import com.example.appmcmovilcare_gruporomero.ui.screens.RegistroScreen
import com.example.appmcmovilcare_gruporomero.ui.screens.ResumenScreen
import com.example.appmcmovilcare_gruporomero.ui.screens.AdminDashboardScreen
import com.example.appmcmovilcare_gruporomero.ui.screens.AdminLoginScreen
import com.example.appmcmovilcare_gruporomero.ui.screens.EditarSolicitudScreen
import com.example.appmcmovilcare_gruporomero.ui.screens.AccountProfileScreen
import com.example.appmcmovilcare_gruporomero.ui.theme.AppMCmovilCare_GrupoRomeroTheme
import com.example.appmcmovilcare_gruporomero.viewmodel.UsuarioViewModel

class MainActivity : ComponentActivity() {

    private val usuarioViewModel: UsuarioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppMCmovilCare_GrupoRomeroTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    var destinoDespuesDeAcceso by remember { mutableStateOf(Screen.Registro.route) }

                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route
                    ) {
                        composable(Screen.Home.route) {
                            HomeScreenCompacta(
                                viewModel = usuarioViewModel,
                                onNavegarARegistro = {
                                    if (usuarioViewModel.adminUiState.value.role == "CLIENTE") {
                                        navController.navigate(Screen.Registro.route)
                                    } else {
                                        destinoDespuesDeAcceso = Screen.Registro.route
                                        navController.navigate(Screen.AdminLogin.route)
                                    }
                                },
                                onNavegarAListaSolicitudes = {
                                    if (usuarioViewModel.adminUiState.value.token != null &&
                                        usuarioViewModel.adminUiState.value.role != "CLIENTE") {
                                        navController.navigate(Screen.ListaSolicitudes.route)
                                    } else {
                                        destinoDespuesDeAcceso = Screen.ListaSolicitudes.route
                                        navController.navigate(Screen.AdminLogin.route)
                                    }
                                },
                                onNavegarAEditarSolicitud = {
                                    if (usuarioViewModel.adminUiState.value.role == "CLIENTE") {
                                        navController.navigate(Screen.EditarSolicitud.route)
                                    } else {
                                        destinoDespuesDeAcceso = Screen.EditarSolicitud.route
                                        navController.navigate(Screen.AdminLogin.route)
                                    }
                                },
                                onNavegarAAcceso = {
                                    destinoDespuesDeAcceso = Screen.Registro.route
                                    navController.navigate(Screen.AdminLogin.route)
                                },
                                onNavegarAPerfil = { navController.navigate(Screen.Perfil.route) }
                            )
                        }
                        composable(Screen.Registro.route) {
                            RegistroScreen(
                                viewModel = usuarioViewModel,
                                onNavegarAResumen = {
                                    navController.navigate(Screen.Resumen.route) {
                                        popUpTo(Screen.Home.route)
                                    }
                                },
                                onVolver = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable(Screen.Resumen.route) {
                            ResumenScreen(
                                viewModel = usuarioViewModel,
                                onNuevaOrden = {
                                    navController.navigate(Screen.Registro.route)
                                }
                            )
                        }
                        composable(Screen.ListaSolicitudes.route) {
                            AdminDashboardScreen(
                                viewModel = usuarioViewModel,
                                onCerrarSesion = {
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Home.route) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                        composable(Screen.AdminLogin.route) {
                            AdminLoginScreen(
                                viewModel = usuarioViewModel,
                                onVolver = { navController.popBackStack() },
                                onLoginExitoso = {
                                    val role = usuarioViewModel.adminUiState.value.role
                                    val route = when {
                                        role == "CLIENTE" && destinoDespuesDeAcceso == Screen.ListaSolicitudes.route -> Screen.Home.route
                                        role == "CLIENTE" -> destinoDespuesDeAcceso
                                        else -> Screen.ListaSolicitudes.route
                                    }
                                    navController.navigate(route) {
                                        popUpTo(Screen.AdminLogin.route) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(Screen.EditarSolicitud.route) {
                            EditarSolicitudScreen(
                                viewModel = usuarioViewModel,
                                onVolver = { navController.popBackStack() }
                            )
                        }
                        composable(Screen.Perfil.route) {
                            AccountProfileScreen(
                                viewModel = usuarioViewModel,
                                onVolver = { navController.popBackStack() },
                                onCerrarSesion = {
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Home.route) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}