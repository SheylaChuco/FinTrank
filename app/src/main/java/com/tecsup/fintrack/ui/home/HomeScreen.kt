package com.tecsup.fintrack.ui.home


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tecsup.fintrack.data.local.AppDatabase
import com.tecsup.fintrack.data.local.Categorias
import com.tecsup.fintrack.data.local.Movimiento
import com.tecsup.fintrack.data.local.TipoMovimiento
import com.tecsup.fintrack.data.repository.MovimientoRepository
import com.tecsup.fintrack.ui.detail.DetailBottomSheet
import com.tecsup.fintrack.ui.theme.Background
import com.tecsup.fintrack.ui.theme.CambioCardBg
import com.tecsup.fintrack.ui.theme.CardColor
import com.tecsup.fintrack.ui.theme.ColorGasto
import com.tecsup.fintrack.ui.theme.ColorIngreso
import com.tecsup.fintrack.ui.theme.GastoCardBg
import com.tecsup.fintrack.ui.theme.IconTint
import com.tecsup.fintrack.ui.theme.IngresoCardBg
import com.tecsup.fintrack.ui.theme.SaldoCardBg
import com.tecsup.fintrack.ui.theme.SaldoCardBorder
import com.tecsup.fintrack.ui.theme.TextSecondary
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import com.google.firebase.auth.FirebaseAuth
import com.tecsup.fintrack.ui.theme.DividerColor

private data class SaldoUiState(
    val backgroundColor: Color,
    val borderColor: Color,
    val estado: String,
    val estadoColor: Color,
    val mensaje: String
)
@Composable
fun HomeScreen(
    onNuevoGasto: () -> Unit,
    onNuevoIngreso: () -> Unit,
    onEditarMovimiento: (Int, String) -> Unit,
    onVerTipoCambio: () -> Unit,
    onCerrarSesion: () -> Unit = {}
) {
    val context = LocalContext.current


    val repository = remember {
        MovimientoRepository(
            AppDatabase.getDatabase(context).movimientoDao()
        )
    }


    val viewModel: HomeViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                HomeViewModel(repository)
            }
        }


    )


    val uiState by viewModel.uiState.collectAsState()


    var movimientoSeleccionadoId by remember {
        mutableStateOf<Int?>(null)
    }


    Scaffold(
        containerColor = Background,


        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Background.copy(alpha = 0.95f)
                    )
                    .navigationBarsPadding()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                DoubleFab(
                    onNuevoGasto = onNuevoGasto,
                    onNuevoIngreso = onNuevoIngreso
                )
            }
        }
    ) { paddingValues ->


        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .statusBarsPadding()
        ) {


            // ── Header fijo ──────────────────────────────────────────────
            FinTrackTopBar(onCerrarSesion = onCerrarSesion)


            // ── Sección estática ─────────────────────────────────────────
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(modifier = Modifier.height(4.dp))


                TarjetaSaldo(
                    saldo = uiState.saldo
                )


                FilaResumen(
                    totalIngresos = uiState.totalIngresos,
                    totalGastos = uiState.totalGastos
                )


                TarjetaTipoCambio(
                    onClick = onVerTipoCambio
                )


                Spacer(modifier = Modifier.height(4.dp))
            }


            // ── Lista scrolleable ────────────────────────────────────────
            SeccionMovimientos(
                movimientos = uiState.movimientos,
                isLoading = uiState.isLoading,
                onMovimientoClick = {
                    movimientoSeleccionadoId = it
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            )
        }
    }


    // ── Bottom Sheet detalle ───────────────────────────────────────────
    movimientoSeleccionadoId?.let { id ->
        DetailBottomSheet(
            movimientoId = id,
            onDismiss = {
                movimientoSeleccionadoId = null
            },
            onEditar = { editId, tipo ->
                movimientoSeleccionadoId = null
                onEditarMovimiento(editId, tipo)
            },
            onEliminado = {
                movimientoSeleccionadoId = null
            }
        )
    }
}


// ─── Top Bar ─────────────────────────────────────────────────────────────────
@Composable
private fun FinTrackTopBar(onCerrarSesion: () -> Unit) {
    var menuExpandido by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box {
            IconButton(onClick = { menuExpandido = true }) {
                Icon(
                    imageVector = Icons.Outlined.Menu,
                    contentDescription = "Menú",
                    tint = IconTint,
                    modifier = Modifier.size(24.dp)
                )
            }

            DropdownMenu(
                expanded = menuExpandido,
                onDismissRequest = { menuExpandido = false }
            ) {
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("👤", fontSize = 16.sp)
                            Text(
                                text = FirebaseAuth.getInstance()
                                    .currentUser?.email ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    },
                    onClick = {}
                )
                HorizontalDivider()
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("🚪", fontSize = 16.sp)
                            Text(
                                text = "Cerrar sesión",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ColorGasto
                            )
                        }
                    },
                    onClick = {
                        menuExpandido = false
                        onCerrarSesion()
                    }
                )
            }
        }

        Text(
            text = "FinTrack",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White
        )

        IconButton(onClick = { }) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = "Notificaciones",
                tint = IconTint,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// ─── Tarjeta saldo ────────────────────────────────────────────────────────────
@Composable
private fun TarjetaSaldo(saldo: Double) {


    val saldoUiState = when {
        saldo > 0 -> SaldoUiState(
            backgroundColor = SaldoCardBg,
            borderColor = SaldoCardBorder,
            estado = "SALUDABLE",
            estadoColor = ColorIngreso,
            mensaje = "Tu dinero está bajo control"
        )


        saldo < 0 -> SaldoUiState(
            backgroundColor = Color(0xFF2D1414),
            borderColor = Color(0xFF8B3A3A),
            estado = "RIESGO",
            estadoColor = ColorGasto,
            mensaje = "Tus gastos superan tus ingresos"
        )


        else -> SaldoUiState(
            backgroundColor = CardColor,
            borderColor = DividerColor,
            estado = "INICIAL",
            estadoColor = TextSecondary,
            mensaje = "Comienza registrando movimientos"
        )
    }


    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = saldoUiState.borderColor,
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = saldoUiState.backgroundColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 24.dp,
                    vertical = 22.dp
                )
        ) {


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {


                Text(
                    text = "Saldo disponible",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )


                Text(
                    text = saldoUiState.estado,
                    color = saldoUiState.estadoColor,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }


            Spacer(modifier = Modifier.height(8.dp))


            Text(
                text = "S/ %.2f".format(saldo),
                style = MaterialTheme.typography.displayLarge,
                color = if (saldo < 0) ColorGasto else Color.White
            )


            Spacer(modifier = Modifier.height(4.dp))


            Text(
                text = saldoUiState.mensaje,
                style = MaterialTheme.typography.labelSmall,
                color = saldoUiState.estadoColor
            )
        }
    }
}


// ─── Fila resumen ingresos / gastos ──────────────────────────────────────────
@Composable
private fun FilaResumen(totalIngresos: Double, totalGastos: Double) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TarjetaResumen(
            etiqueta = "Ingresos",
            monto = totalIngresos,
            colorFondo = IngresoCardBg,
            colorAcento = ColorIngreso,
            icono = "↑",
            modifier = Modifier.weight(1f)
        )
        TarjetaResumen(
            etiqueta = "Gastos",
            monto = totalGastos,
            colorFondo = GastoCardBg,
            colorAcento = ColorGasto,
            icono = "↓",
            modifier = Modifier.weight(1f)
        )
    }
}


@Composable
private fun TarjetaResumen(
    etiqueta: String,
    monto: Double,
    colorFondo: Color,
    colorAcento: Color,
    icono: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colorFondo),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(colorAcento),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = icono,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = etiqueta,
                    style = MaterialTheme.typography.labelMedium,
                    color = colorAcento
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "S/ %.2f".format(monto),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Text(
                text = "Este mes",
                style = MaterialTheme.typography.labelSmall,
                color = colorAcento.copy(alpha = 0.65f)
            )
        }
    }
}


// ─── Tarjeta tipo de cambio ───────────────────────────────────────────────────
@Composable
private fun TarjetaTipoCambio(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CambioCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0D2840)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "💱", fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tipo de cambio",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Consultar tasa PEN → USD",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Text(
                text = "›",
                fontSize = 22.sp,
                color = TextSecondary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


// ─── Sección movimientos (solo esta parte scrollea) ──────────────────────────
@Composable
private fun SeccionMovimientos(
    movimientos: List<Movimiento>,
    isLoading: Boolean,
    onMovimientoClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // Encabezado fijo de la sección
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "☰", fontSize = 15.sp, color = TextSecondary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Todos los movimientos",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }


        // Lista scrolleable dentro de su área asignada
        if (!isLoading && movimientos.isEmpty()) {
            MensajeListaVacia()
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                items(movimientos, key = { it.id }) { movimiento ->
                    MovimientoRow(
                        movimiento = movimiento,
                        onClick = { onMovimientoClick(movimiento.id) }
                    )
                }
                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }
}


@Composable
private fun MensajeListaVacia() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "💸", fontSize = 40.sp)
        Text(
            text = "Aún no tienes movimientos",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Text(
            text = "Usa los botones + para registrar",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}


@Composable
private fun MovimientoRow(movimiento: Movimiento, onClick: () -> Unit) {
    val esIngreso = movimiento.tipo == TipoMovimiento.INGRESO
    val color = if (esIngreso) ColorIngreso else ColorGasto
    val signo = if (esIngreso) "+" else "-"
    val emoji = Categorias.obtenerEmoji(movimiento.categoria)


    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 22.sp)
        }


        Spacer(modifier = Modifier.width(12.dp))


        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = movimiento.categoria,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Text(
                text = movimiento.fecha,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }


        Text(
            text = "$signo S/ %.2f".format(movimiento.monto),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}


// ─── FABs circulares como en el prototipo ────────────────────────────────────
@Composable
private fun DoubleFab(
    onNuevoGasto: () -> Unit,
    onNuevoIngreso: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Ingreso (verde)
        FloatingActionButton(
            onClick = onNuevoIngreso,
            containerColor = ColorIngreso,
            shape = CircleShape,
            modifier = Modifier.size(64.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Nuevo ingreso",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Ingreso",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }


        // Gasto (rojo)
        FloatingActionButton(
            onClick = onNuevoGasto,
            containerColor = ColorGasto,
            shape = CircleShape,
            modifier = Modifier.size(64.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Símbolo "−" para gasto (diferencia visual con el ingreso)
                Text(
                    text = "−",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 22.sp
                )
                Text(
                    text = "Gasto",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
