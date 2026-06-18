package com.tecsup.fintrack.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tecsup.fintrack.data.local.Movimiento
import com.tecsup.fintrack.data.repository.MovimientoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetailUiState(
    val movimiento: Movimiento? = null,
    val isLoading: Boolean = true,
    val eliminado: Boolean = false
)

class DetailViewModel(
    private val movimientoId: Int,
    private val repository: MovimientoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        cargarMovimiento()
    }

    private fun cargarMovimiento() {
        viewModelScope.launch {
            val movimiento = repository.obtenerPorId(movimientoId)
            _uiState.value = _uiState.value.copy(
                movimiento = movimiento,
                isLoading = false
            )
        }
    }

    fun eliminarMovimiento() {
        viewModelScope.launch {
            _uiState.value.movimiento?.let { movimiento ->
                repository.eliminar(movimiento)
                _uiState.value = _uiState.value.copy(eliminado = true)
            }
        }
    }
}