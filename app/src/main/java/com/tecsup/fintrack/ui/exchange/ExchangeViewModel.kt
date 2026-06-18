package com.tecsup.fintrack.ui.exchange

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tecsup.fintrack.data.repository.TipoCambioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ExchangeUiState(
    val tasaCambio: Double? = null,
    val montoSoles: String = "",
    val montoDolares: Double? = null,
    val isLoading: Boolean = true,
    val mensajeError: String? = null
)

class ExchangeViewModel(
    private val repository: TipoCambioRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExchangeUiState())
    val uiState: StateFlow<ExchangeUiState> = _uiState.asStateFlow()

    init {
        consultarTipoCambio()
    }

    fun consultarTipoCambio() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, mensajeError = null)

            repository.obtenerTasaCambioUSD()
                .onSuccess { tasa ->
                    _uiState.value = _uiState.value.copy(
                        tasaCambio = tasa,
                        isLoading = false
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        mensajeError = "No se pudo obtener el tipo de cambio. Verifica tu conexión a internet."
                    )
                }
        }
    }

    fun onMontoSolesChange(value: String) {
        val tasa = _uiState.value.tasaCambio
        val montoDouble = value.toDoubleOrNull()

        val montoDolares = if (tasa != null && montoDouble != null) {
            montoDouble * tasa
        } else {
            null
        }

        _uiState.value = _uiState.value.copy(
            montoSoles = value,
            montoDolares = montoDolares
        )
    }
}