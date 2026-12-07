package com.ucam.focus.ui.screens.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.focus.data.repository.AsignaturaRepository
import com.ucam.focus.data.repository.SesionRepository
import com.ucam.focus.data.repository.UsuarioRepository
import com.ucam.focus.domain.modelo.Asignatura
import com.ucam.focus.domain.reglas.ReglasEstadisticas
import com.ucam.focus.ui.components.DatosAsignatura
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

/** Una asignatura con lo que lleva esta semana, para la barrita de su tarjeta. */
data class AsignaturaInicio(val asignatura: Asignatura, val minutosSemana: Int) {
    val progresoSemana: Float
        get() = if (asignatura.objetivoSemanalMin == 0) 0f else minutosSemana.toFloat() / asignatura.objetivoSemanalMin
}

data class InicioEstado(
    val cargando: Boolean = true,
    val nombre: String = "",
    val minutosHoy: Int = 0,
    val minutosSemana: Int = 0,
    val objetivoSemana: Int = 0,
    val racha: Int = 0,
    val mejorRacha: Int = 0,
    val asignaturas: List<AsignaturaInicio> = emptyList(),
    /** Asignatura con la que se estudió por última vez (para el botón Estudiar). */
    val ultimaAsignaturaId: Long? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class InicioViewModel @Inject constructor(
    private val usuarios: UsuarioRepository,
    private val asignaturas: AsignaturaRepository,
    sesiones: SesionRepository,
) : ViewModel() {

    private val zona = ZoneId.systemDefault()

    /** Junta usuario, asignaturas y sesiones en un único estado (StateFlow con stateIn, Tema 3.2). */
    val estado: StateFlow<InicioEstado> = usuarios.usuarioId.flatMapLatest { id ->
        if (id == null) {
            flowOf(InicioEstado(cargando = false))
        } else {
            combine(
                usuarios.usuarioActual,
                asignaturas.asignaturasDe(id),
                sesiones.sesionesDeUsuario(id),
            ) { usuario, lista, todas ->
                val hoy = LocalDate.now(zona)
                val lunes = hoy.minusDays((hoy.dayOfWeek.value - 1).toLong())
                val deEstaSemana = todas.filter { !ReglasEstadisticas.dia(it.inicio, zona).isBefore(lunes) }
                val semanaPorAsignatura = deEstaSemana.groupBy { it.asignaturaId }
                    .mapValues { (_, s) -> s.sumOf { it.minutosEstudio } }
                val dias = ReglasEstadisticas.diasConEstudio(todas, zona)
                InicioEstado(
                    cargando = false,
                    nombre = usuario?.nombre.orEmpty(),
                    minutosHoy = ReglasEstadisticas.minutosDe(todas, hoy, zona),
                    minutosSemana = deEstaSemana.sumOf { it.minutosEstudio },
                    objetivoSemana = lista.sumOf { it.objetivoSemanalMin },
                    racha = ReglasEstadisticas.rachaActual(dias, hoy),
                    mejorRacha = ReglasEstadisticas.mejorRacha(dias),
                    asignaturas = lista.map { AsignaturaInicio(it, semanaPorAsignatura[it.id] ?: 0) },
                    ultimaAsignaturaId = todas.maxByOrNull { it.inicio }?.asignaturaId ?: lista.firstOrNull()?.id,
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InicioEstado())

    fun crearAsignatura(datos: DatosAsignatura) {
        val id = usuarios.usuarioId.value ?: return
        viewModelScope.launch {
            asignaturas.crear(id, datos.nombre, datos.descripcion, datos.icono, datos.objetivoSemanalMin)
        }
    }
}
