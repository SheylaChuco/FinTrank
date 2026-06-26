package com.tecsup.fintrack.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tecsup.fintrack.data.local.Movimiento
import com.tecsup.fintrack.data.local.TipoMovimiento
import com.tecsup.fintrack.data.repository.MovimientoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val movimientos: List<Movimiento> = emptyList(),
    val totalIngresos: Double = 0.0,
    val totalGastos: Double = 0.0,
    val saldo: Double = 0.0,
    val isLoading: Boolean = true
)

class HomeViewModel(
    private val repository: MovimientoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        // Inicia escucha de Firestore que mantiene Room sincronizado
        repository.iniciarEscuchaFirestore()
        // La UI observa Room (cache local) — cumple RF-27
        observarMovimientos()
    }

    private fun observarMovimientos() {
        viewModelScope.launch {
            repository.obtenerTodos().collect { lista ->
                val ingresos = lista
                    .filter { it.tipo == TipoMovimiento.INGRESO }
                    .sumOf { it.monto }
                val gastos = lista
                    .filter { it.tipo == TipoMovimiento.GASTO }
                    .sumOf { it.monto }
                _uiState.value = HomeUiState(
                    movimientos = lista,
                    totalIngresos = ingresos,
                    totalGastos = gastos,
                    saldo = ingresos - gastos,
                    isLoading = false
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Detiene la escucha de Firestore cuando el ViewModel se destruye
        repository.detenerEscuchaFirestore()
    }
}