package com.tecsup.fintrack

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.tecsup.fintrack.data.local.crearCanalNotificacion
import com.tecsup.fintrack.data.local.programarNotificacionDiaria
import com.tecsup.fintrack.ui.navigation.FinTrackNavGraph
import com.tecsup.fintrack.ui.theme.FinTrackTheme

class MainActivity : ComponentActivity() {

    // ─── Launcher para solicitar permiso de notificaciones (RF-29) ───────────
    private val solicitarPermisoNotificacion = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            programarNotificacionDiaria(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Crear canal y solicitar permiso (RF-28, RF-29)
        crearCanalNotificacion(this)
        solicitarPermisoNotificaciones()

        setContent {
            FinTrackTheme {
                FinTrackNavGraph()
            }
        }
    }

    // ─── Solicita permiso en Android 13+ o programa directo en versiones anteriores
    private fun solicitarPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permiso = android.Manifest.permission.POST_NOTIFICATIONS
            when {
                ContextCompat.checkSelfPermission(this, permiso) ==
                        PackageManager.PERMISSION_GRANTED -> {
                    programarNotificacionDiaria(this)
                }
                else -> {
                    solicitarPermisoNotificacion.launch(permiso)
                }
            }
        } else {
            programarNotificacionDiaria(this)
        }
    }
}