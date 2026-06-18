package com.tecsup.fintrack.ui.exchange


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tecsup.fintrack.data.repository.TipoCambioRepository
import com.tecsup.fintrack.ui.theme.Background
import com.tecsup.fintrack.ui.theme.CardColor
import com.tecsup.fintrack.ui.theme.ColorGasto
import com.tecsup.fintrack.ui.theme.ColorIngreso
import com.tecsup.fintrack.ui.theme.SurfaceVariant
import com.tecsup.fintrack.ui.theme.TextSecondary


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExchangeScreen(
    onVolver: () -> Unit
) {
    val repository = remember { TipoCambioRepository() }
    val viewModel: ExchangeViewModel = viewModel(
        factory = viewModelFactory {
            initializer { ExchangeViewModel(repository) }
        }
    )
    val uiState by viewModel.uiState.collectAsState()
    val mensajeError = uiState.mensajeError


    Scaffold(
        topBar = { ExchangeTopBar(onVolver = onVolver) },
        containerColor = Background
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading -> EstadoCargando()
                mensajeError != null -> EstadoError(
                    mensaje = mensajeError,
                    onReintentar = viewModel::consultarTipoCambio
                )
                else -> ContenidoExchange(
                    tasa = uiState.tasaCambio ?: 0.0,
                    montoSoles = uiState.montoSoles,
                    montoDolares = uiState.montoDolares,
                    onMontoChange = viewModel::onMontoSolesChange
                )
            }
        }
    }
}




@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExchangeTopBar(onVolver: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = "Tipo de cambio",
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
private fun EstadoCargando() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CircularProgressIndicator(color = ColorIngreso, modifier = Modifier.size(48.dp))
        Text(
            text = "Consultando tipo de cambio...",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}


@Composable
private fun EstadoError(
    mensaje: String,
    onReintentar: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = "⚠️", fontSize = 48.sp)
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Button(
            onClick = onReintentar,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SurfaceVariant)
        ) {
            Icon(
                Icons.Default.Refresh,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text("Reintentar", color = Color.White)
        }
    }
}


@Composable
private fun ContenidoExchange(
    tasa: Double,
    montoSoles: String,
    montoDolares: Double?,
    onMontoChange: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        EmojiIconoExchange()


        TasaActual(tasa = tasa)


        CampoMontoSoles(
            montoSoles = montoSoles,
            onMontoChange = onMontoChange
        )


        ResultadoDolares(montoDolares = montoDolares)
    }
}


@Composable
private fun EmojiIconoExchange() {
    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "💱", fontSize = 40.sp)
    }
}


@Composable
private fun TasaActual(tasa: Double) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "Tipo de cambio actual",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Text(
            text = "1 PEN = %.4f USD".format(tasa),
            style = MaterialTheme.typography.headlineMedium,
            color = ColorIngreso,
            fontWeight = FontWeight.Bold
        )
    }
}


@Composable
private fun CampoMontoSoles(
    montoSoles: String,
    onMontoChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceVariant)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Monto en Soles",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        OutlinedTextField(
            value = montoSoles,
            onValueChange = onMontoChange,
            placeholder = { Text("0.00", color = TextSecondary) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ColorIngreso,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = ColorIngreso,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            textStyle = androidx.compose.ui.text.TextStyle(
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            ),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }
}


@Composable
private fun ResultadoDolares(montoDolares: Double?) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardColor)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Resultado",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Text(
            text = montoDolares?.let { "USD %.2f".format(it) } ?: "—",
            style = MaterialTheme.typography.headlineMedium,
            color = ColorIngreso,
            fontWeight = FontWeight.Bold
        )
    }
}
