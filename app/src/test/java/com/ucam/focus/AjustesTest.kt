package com.ucam.focus

import com.ucam.focus.domain.modelo.AjustesPomodoro
import org.junit.Assert.assertEquals
import org.junit.Test

class AjustesTest {

    @Test
    fun `los tiempos por defecto son 25, 5 y 15`() {
        assertEquals(AjustesPomodoro(25, 5, 15, 4), AjustesPomodoro())
    }

    @Test
    fun `los ajustes no se salen de los limites`() {
        assertEquals(AjustesPomodoro(5, 1, 5), AjustesPomodoro(0, 0, 0).limitado())
        assertEquals(AjustesPomodoro(60, 15, 30), AjustesPomodoro(90, 20, 45).limitado())
        assertEquals(AjustesPomodoro(), AjustesPomodoro().limitado())
    }
}
