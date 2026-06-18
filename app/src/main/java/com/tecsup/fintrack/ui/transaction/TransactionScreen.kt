package com.tecsup.fintrack.ui.transaction


import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tecsup.fintrack.data.local.AppDatabase
import com.tecsup.fintrack.data.repository.MovimientoRepository
import com.tecsup.fintrack.ui.theme.Background
import com.tecsup.fintrack.ui.theme.CardColor
import com.tecsup.fintrack.ui.theme.ColorGasto
import com.tecsup.fintrack.ui.theme.ColorIngreso
import com.tecsup.fintrack.ui.theme.SurfaceVariant
import com.tecsup.fintrack.ui.theme.TextSecondary
import java.time.LocalDate
import com.tecsup.fintrack.data.local.TipoMovimiento


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionScreen(
    tipo: String,
    movimientoId: Int?,
    onGuardado: () -> Unit,
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember {
        MovimientoRepository(AppDatabase.getDatabase(context).movimientoDao())
    }
    val viewModel: TransactionViewModel = viewModel(
        factory = viewModelFactory {
            initializer { TransactionViewModel(tipo, movimientoId, repository) }
        }
    )
    val uiState by viewModel.uiState.collectAsState()
    val colorAccento = if (tipo == TipoMovimiento.INGRESO) ColorIngreso else ColorGasto


    LaunchedEffect(uiState.guardadoExitoso) {
        if (uiState.guardadoExitoso) onGuardado()
    }


    Scaffold(
        topBar = { TransactionTopBar(tipo = tipo, onVolver = onVolver) },
        containerColor = Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))


            MontoInput(
                monto = uiState.monto,
                colorAccento = colorAccento,
                onMontoChange = viewModel::onMontoChange
            )


            SeccionCategorias(
                categorias = uiState.categorias,
                categoriaSeleccionada = uiState.categoriaSeleccionada,
                colorAccento = colorAccento,
                onCategoriaClick = viewModel::onCategoriaChange
            )


            FechaSelector(
                fechaLegible = viewModel.formatearFechaLegible(uiState.fecha),
                colorAccento = colorAccento,
                onFechaClick = {
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            viewModel.onFechaChange(LocalDate.of(year, month + 1, day))
                        },
                        uiState.fecha.year,
                        uiState.fecha.monthValue - 1,
                        uiState.fecha.dayOfMonth
                    ).show()
                }
            )


            DescripcionInput(
                descripcion = uiState.descripcion,
                onDescripcionChange = viewModel::onDescripcionChange
            )


            uiState.mensajeError?.let { error ->
                Text(
                    text = error,
                    color = ColorGasto,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }


            BotonGuardar(
                isLoading = uiState.isLoading,
                colorAccento = colorAccento,
                onClick = viewModel::guardar
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionTopBar(tipo: String, onVolver: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = if (tipo == "INGRESO") "Nuevo ingreso" else "Nuevo gasto",
                style = MaterialTheme.typography.titleLarge
            )
        },
        navigationIcon = {
            IconButton(onClick = onVolver) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Background,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White
        )
    )
}


@Composable
private fun MontoInput(
    monto: String,
    colorAccento: Color,
    onMontoChange: (String) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "S/",
            style = MaterialTheme.typography.headlineMedium,
            color = TextSecondary
        )
        OutlinedTextField(
            value = monto,
            onValueChange = onMontoChange,
            textStyle = androidx.compose.ui.text.TextStyle(
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = Color.White
            ),
            placeholder = {
                Text(
                    text = "0.00",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = TextSecondary,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colorAccento,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = colorAccento
            ),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }
}


@Composable
private fun SeccionCategorias(
    categorias: List<CategoriaItem>,
    categoriaSeleccionada: String,
    colorAccento: Color,
    onCategoriaClick: (String) -> Unit
) {
    Column {
        Text(
            text = "Categoría",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(0.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.height(180.dp)
        ) {
            items(categorias) { categoria ->
                CategoriaChip(
                    categoria = categoria,
                    seleccionada = categoria.nombre == categoriaSeleccionada,
                    colorAccento = colorAccento,
                    onClick = { onCategoriaClick(categoria.nombre) }
                )
            }
        }
    }
}


@Composable
private fun CategoriaChip(
    categoria: CategoriaItem,
    seleccionada: Boolean,
    colorAccento: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (seleccionada) colorAccento.copy(alpha = 0.2f) else SurfaceVariant)
            .border(
                width = if (seleccionada) 1.5.dp else 0.dp,
                color = if (seleccionada) colorAccento else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 4.dp)
    ) {
        Text(text = categoria.emoji, fontSize = 24.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = categoria.nombre,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 1,
            color = if (seleccionada) colorAccento else TextSecondary
        )
    }
}


@Composable
private fun FechaSelector(
    fechaLegible: String,
    colorAccento: Color,
    onFechaClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceVariant)
            .clickable { onFechaClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = fechaLegible,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White
        )
        Icon(
            imageVector = Icons.Default.DateRange,
            contentDescription = "Cambiar fecha",
            tint = colorAccento
        )
    }
}


@Composable
private fun DescripcionInput(
    descripcion: String,
    onDescripcionChange: (String) -> Unit
) {
    OutlinedTextField(
        value = descripcion,
        onValueChange = onDescripcionChange,
        placeholder = { Text("Descripción (opcional)", color = TextSecondary) },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SurfaceVariant,
            unfocusedBorderColor = SurfaceVariant,
            cursorColor = Color.White,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
        maxLines = 3
    )
}


@Composable
private fun BotonGuardar(
    isLoading: Boolean,
    colorAccento: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = colorAccento)
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
        } else {
            Text(
                text = "GUARDAR",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
        }
    }
}
