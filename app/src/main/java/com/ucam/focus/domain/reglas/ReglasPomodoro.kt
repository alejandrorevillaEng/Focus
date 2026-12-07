package com.ucam.focus.domain.reglas

import com.ucam.focus.domain.modelo.AjustesPomodoro
import com.ucam.focus.domain.modelo.EstadoPomodoro
import com.ucam.focus.domain.modelo.Fase

/**
 * Reglas del temporizador, sin Android para poder probarlas con tests.
 *
 * El tiempo se calcula con marcas de hora (ms): lo ya contado más lo que lleva corriendo desde
 * [EstadoPomodoro.corriendoDesde]. Así no se desajusta aunque la pantalla tarde en refrescarse.
 */
object ReglasPomodoro {

    fun transcurridoMs(estado: EstadoPomodoro, ahora: Long): Long =
        estado.acumuladoMs + (estado.corriendoDesde?.let { ahora - it } ?: 0L)

    fun restanteMs(estado: EstadoPomodoro, ajustes: AjustesPomodoro, ahora: Long): Long =
        (ajustes.duracionMs(estado.fase) - transcurridoMs(estado, ahora)).coerceAtLeast(0L)

    /** El tiempo empieza (o vuelve) a correr. Si ya corría no cambia nada. */
    fun arrancar(estado: EstadoPomodoro, ahora: Long): EstadoPomodoro =
        if (estado.corriendo) estado else estado.copy(corriendoDesde = ahora)

    /**
     * El tiempo se para. Si fue por levantar el móvil durante el estudio, cuenta como interrupción.
     */
    fun parar(estado: EstadoPomodoro, ahora: Long, porLevantar: Boolean): EstadoPomodoro {
        if (!estado.corriendo) return estado
        val interrupcion = porLevantar && estado.fase == Fase.ESTUDIO
        return estado.copy(
            acumuladoMs = transcurridoMs(estado, ahora),
            corriendoDesde = null,
            interrupciones = estado.interrupciones + if (interrupcion) 1 else 0,
        )
    }

    /** Tras estudiar toca descanso (largo cada N pomodoros). Tras un descanso, vuelta a estudiar. */
    fun siguienteFase(fase: Fase, pomodorosHechos: Int, ajustes: AjustesPomodoro): Fase = when (fase) {
        Fase.ESTUDIO ->
            if (pomodorosHechos > 0 && pomodorosHechos % ajustes.pomodorosHastaLargo == 0) Fase.DESCANSO_LARGO
            else Fase.DESCANSO_CORTO
        Fase.DESCANSO_CORTO, Fase.DESCANSO_LARGO -> Fase.ESTUDIO
    }

    /**
     * Si la fase actual ha terminado, pasa a la siguiente y devuelve true en [Avance.terminoFase].
     * - Los descansos corren solos (el móvil puede estar levantado).
     * - El estudio espera a que el móvil vuelva a estar boca abajo.
     */
    fun avanzar(estado: EstadoPomodoro, ajustes: AjustesPomodoro, ahora: Long): Avance {
        if (restanteMs(estado, ajustes, ahora) > 0) return Avance(estado, terminoFase = false)

        val eraEstudio = estado.fase == Fase.ESTUDIO
        val hechos = estado.pomodorosHechos + if (eraEstudio) 1 else 0
        val nueva = siguienteFase(estado.fase, hechos, ajustes)
        return Avance(
            estado.copy(
                fase = nueva,
                acumuladoMs = 0L,
                corriendoDesde = if (nueva == Fase.ESTUDIO) null else ahora,
                pomodorosHechos = hechos,
                estudioTotalMs = estado.estudioTotalMs + if (eraEstudio) ajustes.duracionMs(Fase.ESTUDIO) else 0L,
            ),
            terminoFase = true,
        )
    }

    /** Minutos de estudio reales hasta ahora, contando el pomodoro a medias. */
    fun minutosEstudiados(estado: EstadoPomodoro, ahora: Long): Int {
        val actual = if (estado.fase == Fase.ESTUDIO) transcurridoMs(estado, ahora) else 0L
        return ((estado.estudioTotalMs + actual) / 60_000L).toInt()
    }

    data class Avance(val estado: EstadoPomodoro, val terminoFase: Boolean)
}
