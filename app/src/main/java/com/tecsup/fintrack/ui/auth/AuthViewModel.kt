package com.tecsup.fintrack.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.tecsup.fintrack.data.repository.MovimientoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class AuthUiState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val registroExitoso: Boolean = false,
    val mensajeError: String? = null
)

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // ─── Verifica si ya hay sesion activa al abrir la app ────────────────────
    fun verificarSesion() {
        val usuarioActual = auth.currentUser
        _uiState.value = _uiState.value.copy(
            isAuthenticated = usuarioActual != null
        )
    }

    // ─── Registro con correo y contraseña ────────────────────────────────────
    fun registrar(correo: String, contrasena: String) {
        if (!validarCampos(correo, contrasena)) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, mensajeError = null)
            try {
                auth.createUserWithEmailAndPassword(correo, contrasena).await()
                // Cerramos sesion inmediatamente despues del registro
                auth.signOut()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    registroExitoso = true
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    mensajeError = traducirError(e)
                )
            }
        }
    }

    // ─── Inicio de sesion ─────────────────────────────────────────────────────
    fun iniciarSesion(correo: String, contrasena: String) {
        if (!validarCampos(correo, contrasena)) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, mensajeError = null)
            try {
                auth.signInWithEmailAndPassword(correo, contrasena).await()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isAuthenticated = true
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    mensajeError = traducirError(e)
                )
            }
        }
    }

    // ─── Cierre de sesion ─────────────────────────────────────────────────────
    fun cerrarSesion(repository: MovimientoRepository) {
        // Detiene la escucha de Firestore antes de cerrar sesion
        repository.detenerEscuchaFirestore()
        auth.signOut()
        _uiState.value = AuthUiState()
    }

    // ─── Validacion local antes de llamar a Firebase ──────────────────────────
    private fun validarCampos(correo: String, contrasena: String): Boolean {
        return when {
            correo.isBlank() -> {
                _uiState.value = _uiState.value.copy(
                    mensajeError = "Ingresa tu correo electrónico"
                )
                false
            }
            contrasena.isBlank() -> {
                _uiState.value = _uiState.value.copy(
                    mensajeError = "Ingresa tu contraseña"
                )
                false
            }
            contrasena.length < 6 -> {
                _uiState.value = _uiState.value.copy(
                    mensajeError = "La contraseña debe tener al menos 6 caracteres"
                )
                false
            }
            else -> true
        }
    }

    // ─── Traduce los errores de Firebase a mensajes legibles ──────────────────
    private fun traducirError(e: Exception): String {
        return when (e) {
            is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos"
            is FirebaseAuthInvalidUserException -> "No existe una cuenta con ese correo"
            is FirebaseAuthUserCollisionException -> "Este correo ya está registrado"
            is FirebaseAuthWeakPasswordException -> "La contraseña es demasiado débil"
            else -> "Ocurrió un error. Inténtalo de nuevo"
        }
    }
}