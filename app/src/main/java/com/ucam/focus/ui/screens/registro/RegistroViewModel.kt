package com.ucam.focus.ui.screens.registro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.focus.data.repository.UsuarioRepository
import com.ucam.focus.domain.reglas.Validaciones
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegistroEstado(val cargando: Boolean = false, val error: String? = null)

@HiltViewModel
class RegistroViewModel @Inject constructor(private val usuarios: UsuarioRepository) : ViewModel() {

    private val _estado = MutableStateFlow(RegistroEstado())
    val estado: StateFlow<RegistroEstado> = _estado.asStateFlow()

    fun crearCuenta(nombre: String, email: String, contrasena: String, repetida: String) {
        val hayErrores = listOf(
            Validaciones.nombreUsuario(nombre),
            Validaciones.email(email),
            Validaciones.contrasena(contrasena),
            Validaciones.repetirContrasena(contrasena, repetida),
        ).any { it != null }
        if (hayErrores) {
            _estado.update { it.copy(error = "Revisa los campos marcados") }
            return
        }
        _estado.update { RegistroEstado(cargando = true) }
        viewModelScope.launch {
            usuarios.registrar(nombre, email, contrasena)
                .onFailure { e -> _estado.update { RegistroEstado(error = e.message ?: "No se pudo crear la cuenta") } }
                .onSuccess { _estado.update { RegistroEstado() } }
        }
    }

    fun limpiarError() = _estado.update { it.copy(error = null) }
}
