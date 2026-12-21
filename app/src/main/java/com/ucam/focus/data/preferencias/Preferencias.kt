package com.ucam.focus.data.preferencias

import android.content.SharedPreferences
import androidx.core.content.edit
import com.ucam.focus.domain.modelo.AjustesPomodoro
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Datos simples guardados en SharedPreferences (Tema 3.2): quién ha iniciado sesión y los tiempos
 * del pomodoro. Se exponen como StateFlow para que la interfaz reaccione al cambiarlos.
 */
@Singleton
class Preferencias @Inject constructor(private val prefs: SharedPreferences) {

    private val _usuarioId = MutableStateFlow(leerUsuarioId())
    val usuarioId: StateFlow<Long?> = _usuarioId.asStateFlow()

    private val _ajustes = MutableStateFlow(leerAjustes())
    val ajustes: StateFlow<AjustesPomodoro> = _ajustes.asStateFlow()

    fun guardarSesion(id: Long) {
        prefs.edit { putLong(CLAVE_USUARIO, id) }
        _usuarioId.value = id
    }

    fun cerrarSesion() {
        prefs.edit { remove(CLAVE_USUARIO) }
        _usuarioId.value = null
    }

    fun guardarAjustes(ajustes: AjustesPomodoro) {
        val seguros = ajustes.limitado().copy(pomodorosHastaLargo = ajustes.pomodorosHastaLargo.coerceIn(2, 8))
        prefs.edit {
            putInt(CLAVE_ESTUDIO, seguros.minEstudio)
            putInt(CLAVE_CORTO, seguros.minDescansoCorto)
            putInt(CLAVE_LARGO, seguros.minDescansoLargo)
            putInt(CLAVE_TANDA, seguros.pomodorosHastaLargo)
        }
        _ajustes.value = seguros
    }

    private fun leerUsuarioId(): Long? {
        if (!prefs.contains(CLAVE_USUARIO)) return null
        // Un ID <= 0 nunca puede corresponder a una fila válida de Room.
        val id = runCatching { prefs.getLong(CLAVE_USUARIO, -1L) }.getOrDefault(-1L)
        return id.takeIf { it > 0L } ?: run {
            prefs.edit { remove(CLAVE_USUARIO) }
            null
        }
    }

    private fun leerAjustes(): AjustesPomodoro {
        val defecto = AjustesPomodoro()
        fun enteroSeguro(clave: String, valorDefecto: Int): Int =
            runCatching { prefs.getInt(clave, valorDefecto) }.getOrDefault(valorDefecto)

        return AjustesPomodoro(
            minEstudio = enteroSeguro(CLAVE_ESTUDIO, defecto.minEstudio),
            minDescansoCorto = enteroSeguro(CLAVE_CORTO, defecto.minDescansoCorto),
            minDescansoLargo = enteroSeguro(CLAVE_LARGO, defecto.minDescansoLargo),
            pomodorosHastaLargo = enteroSeguro(CLAVE_TANDA, defecto.pomodorosHastaLargo).coerceIn(2, 8),
        ).limitado()
    }

    private companion object {
        const val CLAVE_USUARIO = "usuario_id"
        const val CLAVE_ESTUDIO = "min_estudio"
        const val CLAVE_CORTO = "min_descanso_corto"
        const val CLAVE_LARGO = "min_descanso_largo"
        const val CLAVE_TANDA = "pomodoros_hasta_largo"
    }
}
