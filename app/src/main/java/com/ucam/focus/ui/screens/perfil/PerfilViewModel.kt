package com.ucam.focus.ui.screens.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.focus.data.preferencias.Preferencias
import com.ucam.focus.data.repository.AsignaturaRepository
import com.ucam.focus.data.repository.SesionRepository
import com.ucam.focus.data.repository.UsuarioRepository
import com.ucam.focus.domain.modelo.AjustesPomodoro
import com.ucam.focus.domain.reglas.ReglasEstadisticas
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class PerfilEstado(
    val cargando: Boolean = true,
    val nombre: String = "",
    val email: String = "",
    /** Minutos de los últimos 7 días; el último es hoy. */
    val ultimos7Dias: List<Int> = List(7) { 0 },
    val hoy: LocalDate = LocalDate.now(),
    val racha: Int = 0,
    val mejorRacha: Int = 0,
    val minutosTotales: Int = 0,
    val pomodoros: Int = 0,
    val ajustes: AjustesPomodoro = AjustesPomodoro(),
    /** Para el botón Estudiar de la barra: la última asignatura usada (o la primera). */
    val ultimaAsignaturaId: Long? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PerfilViewModel @Inject constructor(
    private val usuarios: UsuarioRepository,
    asignaturas: AsignaturaRepository,
    sesiones: SesionRepository,
    private val preferencias: Preferencias,
) : ViewModel() {

    private val zona = ZoneId.systemDefault()

    val estado: StateFlow<PerfilEstado> = usuarios.usuarioId.flatMapLatest { id ->
        if (id == null) {
            flowOf(PerfilEstado(cargando = false))
        } else {
            combine(
                usuarios.usuarioActual,
                asignaturas.asignaturasDe(id),
                sesiones.sesionesDeUsuario(id),
                preferencias.ajustes,
            ) { usuario, lista, todas, ajustes ->
                val hoy = LocalDate.now(zona)
                val dias = ReglasEstadisticas.diasConEstudio(todas, zona)
                PerfilEstado(
                    cargando = false,
                    nombre = usuario?.nombre.orEmpty(),
                    email = usuario?.email.orEmpty(),
                    ultimos7Dias = ReglasEstadisticas.minutosPorDia(todas, hoy, zona),
                    hoy = hoy,
                    racha = ReglasEstadisticas.rachaActual(dias, hoy),
                    mejorRacha = ReglasEstadisticas.mejorRacha(dias),
                    minutosTotales = todas.sumOf { it.minutosEstudio },
                    pomodoros = todas.sumOf { it.pomodoros },
                    ajustes = ajustes,
                    ultimaAsignaturaId = todas.maxByOrNull { it.inicio }?.asignaturaId ?: lista.firstOrNull()?.id,
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PerfilEstado())

    /** Guarda los tiempos del pomodoro en SharedPreferences (siempre dentro de los límites). */
    fun cambiarAjustes(nuevos: AjustesPomodoro) = preferencias.guardarAjustes(nuevos.limitado())

    fun restablecerAjustes() = preferencias.guardarAjustes(AjustesPomodoro())

    /** Al cerrar sesión, la navegación vuelve sola al Login (escucha sesionIniciada). */
    fun cerrarSesion() = usuarios.cerrarSesion()

    fun borrarCuenta() {
        val id = usuarios.usuarioId.value ?: return
        viewModelScope.launch { usuarios.eliminarCuenta(id) }
    }
}
