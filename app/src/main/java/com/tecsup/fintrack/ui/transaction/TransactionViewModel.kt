package com.tecsup.fintrack.ui.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tecsup.fintrack.data.local.Categorias
import com.tecsup.fintrack.data.local.Movimiento
import com.tecsup.fintrack.data.repository.MovimientoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class TransactionUiState(
    val id: Int = 0,
    val tipo: String = "",
    val monto: String = "",
    val categoriaSeleccionada: String = "",
    val descripcion: String = "",
    val fecha: LocalDate = LocalDate.now(),
    val categorias: List<CategoriaItem> = emptyList(),
    val isLoading: Boolean = false,
    val guardadoExitoso: Boolean = false,
    val mensajeError: String? = null,
    val esEdicion: Boolean = false
)

data class CategoriaItem(
    val nombre: String,
    val emoji: String
)

class TransactionViewModel(
    private val tipo: String,
    private val movimientoId: Int?,
    private val repository: MovimientoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionUiState())
    val uiState: StateFlow<TransactionUiState> = _uiState.asStateFlow()

    private val categoriasGasto = listOf(
        CategoriaItem("Alimentación", "🍔"),
        CategoriaItem("Transporte", "🚌"),
        CategoriaItem("Hogar", "🏠"),
        CategoriaItem("Estudios", "🎓"),
        CategoriaItem("Salud", "❤️"),
        CategoriaItem("Ropa", "👕"),
        CategoriaItem("Ocio", "🎮"),
        CategoriaItem("Regalos", "🎁"),
        CategoriaItem("Tecnología", "📱"),
        CategoriaItem("Servicios", "⚡"),
        CategoriaItem("Mascotas", "🐾"),
        CategoriaItem("Otros", "•••")
    )

    private val categoriasIngreso = listOf(
        CategoriaItem("Sueldo", "💼"),
        CategoriaItem("Freelance", "💻"),
        CategoriaItem("Beca", "🎓"),
        CategoriaItem("Venta", "🛍️"),
        CategoriaItem("Propina", "💵"),
        CategoriaItem("Otros", "•••")
    )

    init {
        val categorias = if (tipo == "INGRESO") categoriasIngreso else categoriasGasto
        _uiState.value = _uiState.value.copy(
            tipo = tipo,
            categorias = categorias
        )
        if (movimientoId != null) cargarMovimiento(movimientoId)
    }

    private fun cargarMovimiento(id: Int) {
        viewModelScope.launch {
            repository.obtenerPorId(id)?.let { movimiento ->
                _uiState.value = _uiState.value.copy(
                    id = movimiento.id,
                    tipo = movimiento.tipo,
                    monto = movimiento.monto.toString(),
                    categoriaSeleccionada = movimiento.categoria,
                    descripcion = movimiento.descripcion,
                    fecha = parsearFecha(movimiento.fecha),
                    esEdicion = true
                )
            }
        }
    }

    fun onMontoChange(value: String) {
        if (value.all { it.isDigit() || it == '.' }) {
            _uiState.value = _uiState.value.copy(monto = value, mensajeError = null)
        }
    }

    fun onCategoriaChange(value: String) {
        _uiState.value = _uiState.value.copy(categoriaSeleccionada = value)
    }

    fun onDescripcionChange(value: String) {
        _uiState.value = _uiState.value.copy(descripcion = value)
    }

    fun onFechaChange(value: LocalDate) {
        _uiState.value = _uiState.value.copy(fecha = value)
    }

    fun guardar() {
        val estado = _uiState.value

        if (estado.monto.isBlank() || estado.monto.toDoubleOrNull() == null) {
            _uiState.value = estado.copy(mensajeError = "Ingresa un monto válido")
            return
        }

        if (estado.categoriaSeleccionada.isBlank()) {
            _uiState.value = estado.copy(mensajeError = "Selecciona una categoría")
            return
        }

        viewModelScope.launch {
            _uiState.value = estado.copy(isLoading = true)

            val movimiento = Movimiento(
                id = estado.id,
                titulo = estado.categoriaSeleccionada,
                monto = estado.monto.toDouble(),
                tipo = estado.tipo,
                categoria = estado.categoriaSeleccionada,
                descripcion = estado.descripcion,
                fecha = formatearFecha(estado.fecha)
            )

            if (estado.esEdicion) repository.actualizar(movimiento)
            else repository.insertar(movimiento)

            _uiState.value = _uiState.value.copy(isLoading = false, guardadoExitoso = true)
        }
    }

    fun formatearFechaLegible(fecha: LocalDate): String {
        val formatter = DateTimeFormatter.ofPattern("dd MMM, yyyy", Locale("es", "PE"))
        return fecha.format(formatter)
    }

    private fun formatearFecha(fecha: LocalDate): String {
        return fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    }

    private fun parsearFecha(fechaStr: String): LocalDate {
        return try {
            LocalDate.parse(fechaStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        } catch (e: Exception) {
            LocalDate.now()
        }
    }
}