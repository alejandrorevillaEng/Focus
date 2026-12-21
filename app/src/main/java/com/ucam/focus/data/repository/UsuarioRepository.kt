package com.ucam.focus.data.repository

import com.ucam.focus.data.local.dao.UsuarioDao
import com.ucam.focus.data.local.entity.UsuarioEntity
import com.ucam.focus.data.local.toDomain
import com.ucam.focus.data.preferencias.Preferencias
import com.ucam.focus.domain.modelo.Usuario
import com.ucam.focus.domain.reglas.HashContrasena
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** Error que se enseña tal cual al usuario (nombre repetido, contraseña incorrecta…). */
class ErrorDeUsuario(mensaje: String) : Exception(mensaje)

/** Registro, login y sesión. Intermediario entre Room / SharedPreferences y los ViewModel. */
@Singleton
class UsuarioRepository @Inject constructor(
    private val usuarioDao: UsuarioDao,
    private val preferencias: Preferencias,
) {
    val usuarioId: StateFlow<Long?> = preferencias.usuarioId

    @OptIn(ExperimentalCoroutinesApi::class)
    val usuarioActual: Flow<Usuario?> = preferencias.usuarioId.flatMapLatest { id ->
        if (id == null || id <= 0L) flowOf(null) else usuarioDao.observarPorId(id)
            .map { it?.toDomain() }
            .onEach { usuario -> if (usuario == null && preferencias.usuarioId.value == id) preferencias.cerrarSesion() }
    }

    suspend fun registrar(nombre: String, email: String, contrasena: String): Result<Usuario> = runCatching {
        val nombreLimpio = nombre.trim()
        val emailLimpio = email.trim().lowercase()
        if (usuarioDao.buscarPorNombre(nombreLimpio) != null) throw ErrorDeUsuario("Ese nombre de usuario ya existe")
        if (usuarioDao.buscarPorEmail(emailLimpio) != null) throw ErrorDeUsuario("Ya hay una cuenta con ese correo")

        val sal = HashContrasena.generarSal()
        // El hash tarda un poco a propósito: se calcula fuera del hilo principal.
        val hash = withContext(Dispatchers.Default) { HashContrasena.hash(contrasena, sal) }
        val usuario = UsuarioEntity(
            nombre = nombreLimpio,
            email = emailLimpio,
            hashContrasena = hash,
            sal = sal,
            creadoEn = System.currentTimeMillis(),
        )
        val id = usuarioDao.insertar(usuario)
        preferencias.guardarSesion(id)
        usuario.copy(id = id).toDomain()
    }

    suspend fun iniciarSesion(usuarioOEmail: String, contrasena: String): Result<Usuario> = runCatching {
        val texto = usuarioOEmail.trim()
        val usuario = usuarioDao.buscarPorNombre(texto) ?: usuarioDao.buscarPorEmail(texto.lowercase())
        val correcta = usuario != null && withContext(Dispatchers.Default) {
            HashContrasena.verificar(contrasena, usuario.sal, usuario.hashContrasena)
        }
        // Mismo mensaje en los dos casos para no revelar qué usuarios existen.
        if (usuario == null || !correcta) throw ErrorDeUsuario("Usuario o contraseña incorrectos")
        preferencias.guardarSesion(usuario.id)
        usuario.toDomain()
    }

    fun cerrarSesion() = preferencias.cerrarSesion()

    /** Borra la cuenta y, en cascada, sus asignaturas y sesiones. */
    suspend fun eliminarCuenta(usuarioId: Long) {
        usuarioDao.eliminar(usuarioId)
        preferencias.cerrarSesion()
    }
}
