package com.ucam.focus.ui.screens.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.focus.data.preferencias.Preferencias
import com.ucam.focus.data.repository.AsignaturaRepository
import com.ucam.focus.data.repository.SesionRepository
import com.ucam.focus.data.repository.UsuarioRepository
import com.ucam.focus.domain.modelo.AjustesPomodoro
import com.ucam.focus.domain.modelo.IconoAsignatura
import com.ucam.focus.domain.reglas.ReglasEstadisticas
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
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
    val tieneDatosDemo: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PerfilViewModel @Inject constructor(
    private val usuarios: UsuarioRepository,
    private val asignaturas: AsignaturaRepository,
    private val sesiones: SesionRepository,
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
                val tieneDemo = lista.any { it.nombre.startsWith("[Demo]") }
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
                    tieneDatosDemo = tieneDemo,
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PerfilEstado())

    /** Simula datos de prueba coherentes para los últimos 7 días, evitando duplicados. */
    fun simularDatosDePrueba() {
        val id = usuarios.usuarioId.value ?: return
        viewModelScope.launch {
            val lista = asignaturas.asignaturasDe(id).first()
            if (lista.any { it.nombre.startsWith("[Demo]") }) return@launch

            // Crear asignaturas demo identificadas
            val matId = asignaturas.crear(id, "[Demo] Matemáticas", "Cálculo y álgebra", IconoAsignatura.CUBO, 240)
            val progId = asignaturas.crear(id, "[Demo] Programación", "Algoritmos y Compose", IconoAsignatura.DIANA, 300)
            val fisId = asignaturas.crear(id, "[Demo] Física", "Mecánica y ondas", IconoAsignatura.MATRAZ, 180)

            val hoy = LocalDate.now(zona)

            // Generar sesiones coherentes en los últimos 7 días (con días de actividad y descanso)
            // Hace 6 días
            guardarSesionDemo(progId, hoy.minusDays(6), 90, 3, 1)
            guardarSesionDemo(matId, hoy.minusDays(6), 60, 2, 0)

            // Hace 5 días: descanso

            // Hace 4 días
            guardarSesionDemo(matId, hoy.minusDays(4), 45, 2, 0)
            guardarSesionDemo(fisId, hoy.minusDays(4), 45, 2, 1)

            // Hace 3 días
            guardarSesionDemo(progId, hoy.minusDays(3), 75, 3, 0)

            // Hace 2 días: descanso

            // Ayer
            guardarSesionDemo(fisId, hoy.minusDays(1), 60, 2, 0)
            guardarSesionDemo(matId, hoy.minusDays(1), 30, 1, 0)

            // Hoy
            guardarSesionDemo(matId, hoy, 50, 2, 0)
            guardarSesionDemo(progId, hoy, 40, 2, 0)
        }
    }

    private suspend fun guardarSesionDemo(asignaturaId: Long, fecha: LocalDate, minutos: Int, pomodoros: Int, interrupciones: Int) {
        val inicioEpoch = fecha.atTime(10, 0).atZone(zona).toInstant().toEpochMilli()
        val finEpoch = inicioEpoch + (minutos * 60_000L)
        sesiones.guardar(
            asignaturaId = asignaturaId,
            inicio = inicioEpoch,
            fin = finEpoch,
            minutosEstudio = minutos,
            pomodoros = pomodoros,
            interrupciones = interrupciones,
        )
    }

    /** Elimina exclusivamente los datos demo del usuario actual. */
    fun eliminarDatosDePrueba() {
        val id = usuarios.usuarioId.value ?: return
        viewModelScope.launch {
            val lista = asignaturas.asignaturasDe(id).first()
            val demoAsignaturas = lista.filter { it.nombre.startsWith("[Demo]") }
            for (asig in demoAsignaturas) {
                asignaturas.eliminar(asig.id)
            }
        }
    }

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
