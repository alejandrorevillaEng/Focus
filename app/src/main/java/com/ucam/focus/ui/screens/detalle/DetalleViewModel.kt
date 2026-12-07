package com.ucam.focus.ui.screens.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.focus.data.repository.AsignaturaRepository
import com.ucam.focus.data.repository.SesionRepository
import com.ucam.focus.domain.modelo.Asignatura
import com.ucam.focus.domain.modelo.Sesion
import com.ucam.focus.domain.reglas.ReglasEstadisticas
import com.ucam.focus.ui.components.DatosAsignatura
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class DetalleEstado(
    val cargando: Boolean = true,
    val asignatura: Asignatura? = null,
    val sesiones: List<Sesion> = emptyList(),
    val minutosSemana: Int = 0,
) {
    val pomodoros: Int get() = sesiones.sumOf { it.pomodoros }
    val interrupciones: Int get() = sesiones.sumOf { it.interrupciones }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DetalleViewModel @Inject constructor(
    private val asignaturas: AsignaturaRepository,
    sesiones: SesionRepository,
) : ViewModel() {

    /** El id llega como parámetro de navegación: Detalle(asignaturaId). */
    private val id = MutableStateFlow<Long?>(null)

    fun cargar(asignaturaId: Long) {
        id.value = asignaturaId
    }

    val estado: StateFlow<DetalleEstado> = id.filterNotNull().flatMapLatest { asignaturaId ->
        combine(asignaturas.asignatura(asignaturaId), sesiones.sesionesDeAsignatura(asignaturaId)) { asignatura, lista ->
            val zona = ZoneId.systemDefault()
            DetalleEstado(
                cargando = false,
                asignatura = asignatura,
                sesiones = lista,
                minutosSemana = ReglasEstadisticas.minutosEstaSemana(lista, LocalDate.now(zona), zona),
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetalleEstado())

    fun editar(datos: DatosAsignatura) {
        val actual = id.value ?: return
        viewModelScope.launch {
            asignaturas.editar(actual, datos.nombre, datos.descripcion, datos.icono, datos.objetivoSemanalMin)
        }
    }

    fun borrar(alTerminar: () -> Unit) {
        val actual = id.value ?: return
        viewModelScope.launch {
            asignaturas.eliminar(actual)
            alTerminar()
        }
    }
}
