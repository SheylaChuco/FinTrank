package com.tecsup.fintrack.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tecsup.fintrack.ui.theme.Background
import com.tecsup.fintrack.ui.theme.ColorGasto
import com.tecsup.fintrack.ui.theme.TextSecondary

@Composable
fun RegisterScreen(
    onRegistroExitoso: () -> Unit,
    onIrALogin: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var confirmarContrasena by remember { mutableStateOf("") }
    var errorLocal by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(uiState.registroExitoso) {
        if (uiState.registroExitoso) onRegistroExitoso()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            EncabezadoRegistro()

            Spacer(modifier = Modifier.height(8.dp))

            CampoTexto(
                valor = correo,
                onValorChange = {
                    correo = it
                    errorLocal = null
                },
                etiqueta = "Correo electrónico",
                tipo = KeyboardType.Email
            )

            CampoContrasena(
                valor = contrasena,
                onValorChange = {
                    contrasena = it
                    errorLocal = null
                }
            )

            CampoContrasena(
                valor = confirmarContrasena,
                onValorChange = {
                    confirmarContrasena = it
                    errorLocal = null
                },
                etiqueta = "Confirmar contraseña",
                colorAccento = ColorGasto
            )

            val mensajeVisible = errorLocal ?: uiState.mensajeError
            mensajeVisible?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            BotonPrincipal(
                texto = "Crear cuenta",
                isLoading = uiState.isLoading,
                color = ColorGasto,
                onClick = {
                    if (contrasena != confirmarContrasena) {
                        errorLocal = "Las contraseñas no coinciden"
                        return@BotonPrincipal
                    }
                    viewModel.registrar(correo, contrasena)
                }
            )

            TextButton(onClick = onIrALogin) {
                Text(
                    text = "¿Ya tienes cuenta? Inicia sesión",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun EncabezadoRegistro() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Crear cuenta",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White
        )
        Text(
            text = "Regístrate para empezar a controlar\ntus finanzas personales",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}