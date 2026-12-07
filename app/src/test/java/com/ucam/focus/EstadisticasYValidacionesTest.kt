package com.ucam.focus

import com.ucam.focus.domain.modelo.Sesion
import com.ucam.focus.domain.reglas.HashContrasena
import com.ucam.focus.domain.reglas.ReglasEstadisticas
import com.ucam.focus.domain.reglas.Validaciones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class EstadisticasYValidacionesTest {

    private val zona = ZoneId.of("Europe/Madrid")
    private val hoy = LocalDate.of(2026, 12, 7) // lunes

    private fun sesion(dia: LocalDate, minutos: Int) = Sesion(
        id = 0, asignaturaId = 1,
        inicio = dia.atTime(17, 0).atZone(zona).toInstant().toEpochMilli(),
        fin = 0, minutosEstudio = minutos, pomodoros = 1, interrupciones = 0,
    )

    @Test
    fun `la racha cuenta dias seguidos y sigue viva si hoy aun no has estudiado`() {
        val dias = setOf(hoy.minusDays(1), hoy.minusDays(2), hoy.minusDays(3), hoy.minusDays(5))
        assertEquals(3, ReglasEstadisticas.rachaActual(dias, hoy))
        assertEquals(4, ReglasEstadisticas.rachaActual(dias + hoy, hoy))
        assertEquals(0, ReglasEstadisticas.rachaActual(setOf(hoy.minusDays(2)), hoy))
    }

    @Test
    fun `la mejor racha es la mas larga de la historia`() {
        val dias = setOf(1, 2, 3, 4, 7, 8).map { LocalDate.of(2026, 11, it) }.toSet()
        assertEquals(4, ReglasEstadisticas.mejorRacha(dias))
        assertEquals(0, ReglasEstadisticas.mejorRacha(emptySet()))
    }

    @Test
    fun `minutos por dia de la ultima semana, el ultimo es hoy`() {
        val sesiones = listOf(sesion(hoy, 50), sesion(hoy, 25), sesion(hoy.minusDays(6), 30), sesion(hoy.minusDays(9), 99))
        assertEquals(listOf(30, 0, 0, 0, 0, 0, 75), ReglasEstadisticas.minutosPorDia(sesiones, hoy, zona))
    }

    @Test
    fun `la semana empieza el lunes`() {
        val sesiones = listOf(sesion(hoy, 40), sesion(hoy.minusDays(1), 60)) // ayer fue domingo
        assertEquals(40, ReglasEstadisticas.minutosEstaSemana(sesiones, hoy, zona))
    }

    @Test
    fun `formato de duracion`() {
        assertEquals("40 min", ReglasEstadisticas.formatoDuracion(40))
        assertEquals("2 h", ReglasEstadisticas.formatoDuracion(120))
        assertEquals("1 h 25 min", ReglasEstadisticas.formatoDuracion(85))
    }

    @Test
    fun `el hash verifica la contrasena correcta y rechaza otra`() {
        val sal = HashContrasena.generarSal()
        val hash = HashContrasena.hash("estudiar2026", sal)
        assertTrue(HashContrasena.verificar("estudiar2026", sal, hash))
        assertFalse(HashContrasena.verificar("estudiar2027", sal, hash))
        assertNotEquals(hash, HashContrasena.hash("estudiar2026", HashContrasena.generarSal()))
    }

    @Test
    fun `validaciones de los formularios`() {
        assertNull(Validaciones.email("ana@ucam.edu"))
        assertNotNull(Validaciones.email("ana@"))
        assertNotNull(Validaciones.contrasena("corta1"))
        assertNotNull(Validaciones.contrasena("sinnumeros"))
        assertNull(Validaciones.contrasena("estudiar123"))
        assertNotNull(Validaciones.repetirContrasena("a1234567", "b1234567"))
        assertNotNull(Validaciones.nombreUsuario("al"))
        assertNotNull(Validaciones.nombreAsignatura("  "))
        assertNull(Validaciones.objetivoHoras("8"))
        assertNotNull(Validaciones.objetivoHoras("0"))
        assertNotNull(Validaciones.objetivoHoras("ocho"))
    }
}
