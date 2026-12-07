package com.ucam.focus.ui.screens.sesion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.focus.avisos.Avisos
import com.ucam.focus.data.preferencias.Preferencias
import com.ucam.focus.data.repository.AsignaturaRepository
import com.ucam.focus.data.repository.SesionRepository
import com.ucam.focus.domain.modelo.AjustesPomodoro
import com.ucam.focus.domain.modelo.EstadoPomodoro
import com.ucam.focus.domain.modelo.Fase
import com.ucam.focus.domain.reglas.ReglasPomodoro
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Qué está pasando en la sesión. Cada caso se pinta distinto. */
enum class Momento {
    /** Aún no se ha puesto boca abajo (al empezar o al acabar un descanso). */
    ESPERANDO,
    /** Boca abajo: el tiempo de estudio corre. */
    ESTUDIANDO,
    /** Se ha levantado a mitad del estudio: el tiempo está parado. */
    PAUSA,
    /** Descanso: corre solo, el móvil se puede usar. */
    DESCANSO,
}

data class SesionEstado(
    val nombreAsignatura: String = "",
    val momento: Momento = Momento.ESPERANDO,
    val fase: Fase = Fase.ESTUDIO,
    val restanteMs: Long = 0L,
    /** Número del pomodoro en curso dentro de la tanda (1 a 4). */
    val pomodoroEnTanda: Int = 1,
    val pomodorosHastaLargo: Int = 4,
    /** Avance de la tanda de pomodoros, de 0 a 1 (para las barritas). */
    val progresoTanda: Float = 0f,
    val pomodorosHechos: Int = 0,
    val interrupciones: Int = 0,
    val minutosEstudiados: Int = 0,
)

/**
 * Lógica de la pantalla de sesión (MVVM). El reloj se calcula con [ReglasPomodoro] a partir de
 * marcas de hora, y un bucle en viewModelScope lo refresca 4 veces por segundo.
 * Como vive en el ViewModel, la sesión sigue igual aunque se gire la pantalla.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SesionViewModel @Inject constructor(
    asignaturas: AsignaturaRepository,
    private val sesiones: SesionRepository,
    preferencias: Preferencias,
    private val avisos: Avisos,
) : ViewModel() {

    private val ajustes: AjustesPomodoro = preferencias.ajustes.value

    private val asignaturaId = MutableStateFlow<Long?>(null)
    private val pomodoro = MutableStateFlow(EstadoPomodoro())
    private val ahora = MutableStateFlow(System.currentTimeMillis())
    private var bocaAbajo = false
    private var inicio: Long? = null
    private var guardada = false
    private var nombreAsignatura = ""

    fun cargar(id: Long) {
        asignaturaId.value = id
    }

    private val nombre = asignaturaId.filterNotNull()
        .flatMapLatest { asignaturas.asignatura(it) }
        .map { it?.nombre.orEmpty() }

    val estado: StateFlow<SesionEstado> = combine(nombre, pomodoro, ahora) { nombre, p, t ->
        nombreAsignatura = nombre
        aEstado(nombre, p, t)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SesionEstado(restanteMs = ajustes.duracionMs(Fase.ESTUDIO)))

    init {
        viewModelScope.launch {
            while (isActive) {
                delay(250)
                avanzar()
            }
        }
    }

    /** Lo llama el detector de sensores cada vez que el móvil se gira. */
    fun cambiarBocaAbajo(abajo: Boolean) {
        bocaAbajo = abajo
        val t = System.currentTimeMillis()
        val actual = pomodoro.value
        // Los descansos van solos: solo nos importa el móvil durante el estudio.
        if (actual.fase != Fase.ESTUDIO) return
        pomodoro.value = if (abajo) {
            if (inicio == null) inicio = t
            avisos.quitarAvisoLevantado()
            ReglasPomodoro.arrancar(actual, t)
        } else {
            if (actual.corriendo) avisos.movilLevantado(nombreAsignatura)
            ReglasPomodoro.parar(actual, t, porLevantar = true)
        }
        ahora.value = t
    }

    private fun avanzar() {
        val t = System.currentTimeMillis()
        val avance = ReglasPomodoro.avanzar(pomodoro.value, ajustes, t)
        var nuevo = avance.estado
        // Si acaba un descanso con el móvil ya boca abajo, el estudio arranca sin esperar.
        if (avance.terminoFase && nuevo.fase == Fase.ESTUDIO && bocaAbajo) {
            nuevo = ReglasPomodoro.arrancar(nuevo, t)
        }
        pomodoro.value = nuevo
        ahora.value = t
        if (avance.terminoFase) {
            avisos.faseTerminada(nuevo.fase, (ajustes.duracionMs(nuevo.fase) / 60_000L).toInt(), nombreAsignatura)
        }
    }

    /**
     * Guarda la sesión en Room (si se ha estudiado al menos un minuto) y sale.
     * Se llama al deslizar "Terminar" y también al pulsar atrás.
     */
    fun terminar(alTerminar: () -> Unit) {
        val id = asignaturaId.value
        val empezo = inicio
        val t = System.currentTimeMillis()
        val final = pomodoro.value
        avisos.quitarTodo()
        val minutos = ReglasPomodoro.minutosEstudiados(final, t)
        if (guardada || id == null || empezo == null || minutos < 1) {
            alTerminar()
            return
        }
        guardada = true
        viewModelScope.launch {
            sesiones.guardar(
                asignaturaId = id,
                inicio = empezo,
                fin = t,
                minutosEstudio = minutos,
                pomodoros = final.pomodorosHechos,
                interrupciones = final.interrupciones,
            )
            alTerminar()
        }
    }

    override fun onCleared() {
        avisos.quitarTodo()
    }

    private fun aEstado(nombre: String, p: EstadoPomodoro, t: Long): SesionEstado {
        val porTanda = ajustes.pomodorosHastaLargo
        val momento = when {
            p.fase != Fase.ESTUDIO -> Momento.DESCANSO
            p.corriendo -> Momento.ESTUDIANDO
            p.acumuladoMs > 0 -> Momento.PAUSA
            else -> Momento.ESPERANDO
        }
        val hechosEnTanda = p.pomodorosHechos % porTanda
        val fraccionActual = if (p.fase == Fase.ESTUDIO) {
            ReglasPomodoro.transcurridoMs(p, t).toFloat() / ajustes.duracionMs(Fase.ESTUDIO)
        } else 0f
        val progreso = when (p.fase) {
            Fase.DESCANSO_LARGO -> 1f
            else -> (hechosEnTanda + fraccionActual) / porTanda
        }
        return SesionEstado(
            nombreAsignatura = nombre,
            momento = momento,
            fase = p.fase,
            restanteMs = ReglasPomodoro.restanteMs(p, ajustes, t),
            pomodoroEnTanda = if (p.fase == Fase.ESTUDIO) hechosEnTanda + 1 else hechosEnTanda.takeIf { it > 0 } ?: porTanda,
            pomodorosHastaLargo = porTanda,
            progresoTanda = progreso.coerceIn(0f, 1f),
            pomodorosHechos = p.pomodorosHechos,
            interrupciones = p.interrupciones,
            minutosEstudiados = ReglasPomodoro.minutosEstudiados(p, t),
        )
    }
}
