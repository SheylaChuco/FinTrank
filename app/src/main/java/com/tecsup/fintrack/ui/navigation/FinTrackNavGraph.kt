package com.tecsup.fintrack.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tecsup.fintrack.data.local.AppDatabase
import com.tecsup.fintrack.data.repository.MovimientoRepository
import com.tecsup.fintrack.ui.auth.AuthViewModel
import com.tecsup.fintrack.ui.auth.LoginScreen
import com.tecsup.fintrack.ui.auth.RegisterScreen
import com.tecsup.fintrack.ui.exchange.ExchangeScreen
import com.tecsup.fintrack.ui.home.HomeScreen
import com.tecsup.fintrack.ui.transaction.TransactionScreen

object Rutas {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val EXCHANGE = "exchange"
    const val TRANSACTION = "transaction/{tipo}?movimientoId={movimientoId}"

    fun transactionNuevo(tipo: String) = "transaction/$tipo"
    fun transactionEditar(tipo: String, id: Int) = "transaction/$tipo?movimientoId=$id"
}

@Composable
fun FinTrackNavGraph() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val authUiState by authViewModel.uiState.collectAsState()

    // Verifica sesion activa al iniciar la app (RF-20)
    LaunchedEffect(Unit) {
        authViewModel.verificarSesion()
    }

    // Determina pantalla inicial segun sesion activa
    val startDestination = if (authUiState.isAuthenticated) Rutas.HOME else Rutas.LOGIN

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        // ─── Autenticacion ────────────────────────────────────────────────────
        composable(Rutas.LOGIN) {
            LoginScreen(
                onLoginExitoso = {
                    navController.navigate(Rutas.HOME) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                },
                onIrARegistro = {
                    navController.navigate(Rutas.REGISTER)
                },
                viewModel = authViewModel
            )
        }

        composable(Rutas.REGISTER) {
            RegisterScreen(
                onRegistroExitoso = {
                    navController.navigate(Rutas.LOGIN) {
                        popUpTo(Rutas.REGISTER) { inclusive = true }
                    }
                },
                onIrALogin = {
                    navController.popBackStack()
                },
                viewModel = authViewModel
            )
        }

        // ─── Pantallas principales ────────────────────────────────────────────
        composable(Rutas.HOME) {
            HomeScreen(
                onNuevoGasto = {
                    navController.navigate(Rutas.transactionNuevo("GASTO"))
                },
                onNuevoIngreso = {
                    navController.navigate(Rutas.transactionNuevo("INGRESO"))
                },
                onEditarMovimiento = { id, tipo ->
                    navController.navigate(Rutas.transactionEditar(tipo, id))
                },
                onVerTipoCambio = {
                    navController.navigate(Rutas.EXCHANGE)
                },
                onCerrarSesion = {
                    authViewModel.cerrarSesion(
                        MovimientoRepository(
                            AppDatabase.getDatabase(context).movimientoDao()
                        )
                    )
                    navController.navigate(Rutas.LOGIN) {
                        popUpTo(Rutas.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Rutas.TRANSACTION,
            arguments = listOf(
                navArgument("tipo") { type = NavType.StringType },
                navArgument("movimientoId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val tipo = backStackEntry.arguments?.getString("tipo") ?: "GASTO"
            val movimientoId = backStackEntry.arguments?.getInt("movimientoId")
                ?.takeIf { it != -1 }

            TransactionScreen(
                tipo = tipo,
                movimientoId = movimientoId,
                onGuardado = {
                    navController.navigate(Rutas.HOME) {
                        popUpTo(Rutas.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.EXCHANGE) {
            ExchangeScreen(
                onVolver = { navController.popBackStack() }
            )
        }
    }
}