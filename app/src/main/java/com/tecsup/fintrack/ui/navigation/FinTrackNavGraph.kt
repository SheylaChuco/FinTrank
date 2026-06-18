package com.tecsup.fintrack.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tecsup.fintrack.ui.exchange.ExchangeScreen
import com.tecsup.fintrack.ui.home.HomeScreen
import com.tecsup.fintrack.ui.transaction.TransactionScreen

object Rutas {
    const val HOME = "home"
    const val EXCHANGE = "exchange"
    const val TRANSACTION = "transaction/{tipo}?movimientoId={movimientoId}"

    fun transactionNuevo(tipo: String) = "transaction/$tipo"
    fun transactionEditar(tipo: String, id: Int) = "transaction/$tipo?movimientoId=$id"
}

@Composable
fun FinTrackNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Rutas.HOME
    ) {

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