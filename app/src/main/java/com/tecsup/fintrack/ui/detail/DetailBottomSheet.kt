package com.tecsup.fintrack.ui.detail


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tecsup.fintrack.data.local.AppDatabase
import com.tecsup.fintrack.data.local.Movimiento
import com.tecsup.fintrack.data.local.TipoMovimiento
import com.tecsup.fintrack.data.repository.MovimientoRepository
import com.tecsup.fintrack.ui.theme.CardColor
import com.tecsup.fintrack.ui.theme.ColorGasto
import com.tecsup.fintrack.ui.theme.ColorIngreso
import com.tecsup.fintrack.ui.theme.SurfaceVariant
import com.tecsup.fintrack.ui.theme.TextSecondary


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailBottomSheet(
    movimientoId: Int,
    onDismiss: () -> Unit,
    onEditar: (Int, String) -> Unit,
    onEliminado: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember {
        MovimientoRepository(AppDatabase.getDatabase(context).movimientoDao())
    }
    val viewModel: DetailViewModel = viewModel(
        key = "detail_$movimientoId",
        factory = viewModelFactory {
            initializer { DetailViewModel(movimientoId, repository) }
        }
    )
    val uiState by viewModel.uiState.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var mostrarConfirmacion by remember { mutableStateOf(false) }
    val movimientoActual = uiState.movimiento


    LaunchedEffect(uiState.eliminado) {
        if (uiState.eliminado) onEliminado()
    }


    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardColor
    ) {
        when {
            uiState.isLoading -> ContenidoCargando()
            movimientoActual == null -> ContenidoNoEncontrado()
            else -> ContenidoDetalle(
                movimiento = movimientoActual,
                mostrarConfirmacion = mostrarConfirmacion,
                onEditar = { onEditar(movimientoActual.id, movimientoActual.tipo) },
                onEliminarClick = { mostrarConfirmacion = true },
                onConfirmarEliminar = {
                    mostrarConfirmacion = false
                    viewModel.eliminarMovimiento()
                },
                onCancelarEliminar = { mostrarConfirmacion = false }
            )
        }
    }
}


@Composable
private fun ContenidoCargando() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = ColorIngreso)
    }
}


@Composable
private fun ContenidoNoEncontrado() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Movimiento no encontrado",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )
    }
}


@Composable
private fun ContenidoDetalle(
    movimiento: Movimiento,
    mostrarConfirmacion: Boolean,
    onEditar: () -> Unit,
    onEliminarClick: () -> Unit,
    onConfirmarEliminar: () -> Unit,
    onCancelarEliminar: () -> Unit
) {
    val colorTipo = if (movimiento.tipo == TipoMovimiento.INGRESO) ColorIngreso else ColorGasto
    val signo = if (movimiento.tipo == TipoMovimiento.INGRESO) "+" else "-"


    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        IndicadorSheet()


        EncabezadoDetalle(
            categoria = movimiento.categoria,
            monto = movimiento.monto,
            signo = signo,
            colorTipo = colorTipo
        )


        FilaDetalle("Categoría", movimiento.categoria)
        FilaDetalle("Fecha", movimiento.fecha)


        if (movimiento.descripcion.isNotBlank()) {
            FilaDetalle("Descripción", movimiento.descripcion)
        }


        Spacer(modifier = Modifier.height(4.dp))


        if (mostrarConfirmacion) {
            SeccionConfirmacionEliminar(
                onConfirmar = onConfirmarEliminar,
                onCancelar = onCancelarEliminar
            )
        } else {
            BotonesAccion(
                colorTipo = colorTipo,
                onEditar = onEditar,
                onEliminar = onEliminarClick
            )
        }
    }
}


@Composable
private fun IndicadorSheet() {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(SurfaceVariant)
        )
    }
}


@Composable
private fun EncabezadoDetalle(
    categoria: String,
    monto: Double,
    signo: String,
    colorTipo: Color
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = categoria,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "$signo S/ %.2f".format(monto),
            style = MaterialTheme.typography.headlineMedium,
            color = colorTipo,
            fontWeight = FontWeight.Bold
        )
    }
}


@Composable
private fun FilaDetalle(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceVariant)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = etiqueta, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(text = valor, style = MaterialTheme.typography.bodyLarge, color = Color.White)
    }
}


@Composable
private fun BotonesAccion(
    colorTipo: Color,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onEditar,
            modifier = Modifier.weight(1f).height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colorTipo)
        ) {
            Text("✏️ Editar", color = Color.White)
        }
        Button(
            onClick = onEliminar,
            modifier = Modifier.weight(1f).height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SurfaceVariant)
        ) {
            Text("🗑️ Eliminar", color = ColorGasto)
        }
    }
}


@Composable
private fun SeccionConfirmacionEliminar(
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceVariant)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "¿Eliminar este movimiento?",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White
        )
        Text(
            text = "Esta acción no se puede deshacer.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onCancelar,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CardColor)
            ) {
                Text("Cancelar", color = Color.White)
            }
            Button(
                onClick = onConfirmar,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ColorGasto)
            ) {
                Text("Eliminar", color = Color.White)
            }
        }
    }
}
