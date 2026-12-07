package com.ucam.focus.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.focus.data.repository.UsuarioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginEstado(val cargando: Boolean = false, val error: String? = null)

/** Comprueba usuario y contraseña. Si van bien, la sesión se guarda y la navegación lleva a Inicio. */
@HiltViewModel
class LoginViewModel @Inject constructor(private val usuarios: UsuarioRepository) : ViewModel() {

    private val _estado = MutableStateFlow(LoginEstado())
    val estado: StateFlow<LoginEstado> = _estado.asStateFlow()

    fun entrar(usuarioOEmail: String, contrasena: String) {
        if (usuarioOEmail.isBlank() || contrasena.isEmpty()) {
            _estado.update { it.copy(error = "Rellena usuario y contraseña") }
            return
        }
        _estado.update { LoginEstado(cargando = true) }
        viewModelScope.launch {
            usuarios.iniciarSesion(usuarioOEmail, contrasena)
                .onFailure { e -> _estado.update { LoginEstado(error = e.message ?: "No se pudo entrar") } }
                .onSuccess { _estado.update { LoginEstado() } }
        }
    }

    fun limpiarError() = _estado.update { it.copy(error = null) }
}
