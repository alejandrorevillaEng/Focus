package com.ucam.focus

import com.ucam.focus.domain.modelo.AjustesPomodoro
import com.ucam.focus.domain.modelo.EstadoPomodoro
import com.ucam.focus.domain.modelo.Fase
import com.ucam.focus.domain.reglas.ReglasPomodoro
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReglasPomodoroTest {

    private val ajustes = AjustesPomodoro() // 25 / 5 / 15, largo cada 4
    private val minuto = 60_000L

    @Test
    fun `el tiempo solo corre mientras esta arrancado`() {
        var e = ReglasPomodoro.arrancar(EstadoPomodoro(), ahora = 0)
        e = ReglasPomodoro.parar(e, ahora = 10 * minuto, porLevantar = true)
        // Parado 5 minutos: no cuenta
        assertEquals(15 * minuto, ReglasPomodoro.restanteMs(e, ajustes, ahora = 15 * minuto))
        e = ReglasPomodoro.arrancar(e, ahora = 15 * minuto)
        assertEquals(10 * minuto, ReglasPomodoro.restanteMs(e, ajustes, ahora = 20 * minuto))
    }

    @Test
    fun `levantar el movil estudiando cuenta como interrupcion, en descanso no`() {
        var e = ReglasPomodoro.arrancar(EstadoPomodoro(), 0)
        e = ReglasPomodoro.parar(e, minuto, porLevantar = true)
        assertEquals(1, e.interrupciones)

        var descanso = ReglasPomodoro.arrancar(EstadoPomodoro(fase = Fase.DESCANSO_CORTO), 0)
        descanso = ReglasPomodoro.parar(descanso, minuto, porLevantar = true)
        assertEquals(0, descanso.interrupciones)
    }

    @Test
    fun `al acabar un pomodoro toca descanso corto y el descanso corre solo`() {
        val e = ReglasPomodoro.arrancar(EstadoPomodoro(), 0)
        val avance = ReglasPomodoro.avanzar(e, ajustes, 25 * minuto)
        assertTrue(avance.terminoFase)
        assertEquals(Fase.DESCANSO_CORTO, avance.estado.fase)
        assertEquals(1, avance.estado.pomodorosHechos)
        assertTrue(avance.estado.corriendo)
    }

    @Test
    fun `antes de tiempo no avanza`() {
        val e = ReglasPomodoro.arrancar(EstadoPomodoro(), 0)
        assertFalse(ReglasPomodoro.avanzar(e, ajustes, 24 * minuto).terminoFase)
    }

    @Test
    fun `tras el descanso el estudio espera al movil boca abajo`() {
        val e = ReglasPomodoro.arrancar(EstadoPomodoro(fase = Fase.DESCANSO_CORTO), 0)
        val avance = ReglasPomodoro.avanzar(e, ajustes, 5 * minuto)
        assertEquals(Fase.ESTUDIO, avance.estado.fase)
        assertNull(avance.estado.corriendoDesde)
    }

    @Test
    fun `cada cuatro pomodoros el descanso es largo`() {
        assertEquals(Fase.DESCANSO_CORTO, ReglasPomodoro.siguienteFase(Fase.ESTUDIO, 3, ajustes))
        assertEquals(Fase.DESCANSO_LARGO, ReglasPomodoro.siguienteFase(Fase.ESTUDIO, 4, ajustes))
        assertEquals(Fase.DESCANSO_LARGO, ReglasPomodoro.siguienteFase(Fase.ESTUDIO, 8, ajustes))
    }

    @Test
    fun `los minutos estudiados incluyen el pomodoro a medias`() {
        val e = EstadoPomodoro(estudioTotalMs = 25 * minuto, acumuladoMs = 10 * minuto)
        assertEquals(35, ReglasPomodoro.minutosEstudiados(e, ahora = 0))
    }
}
