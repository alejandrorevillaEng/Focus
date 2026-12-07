package com.ucam.focus.domain.reglas

import com.ucam.focus.domain.modelo.Sesion
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Cálculos de Inicio y Perfil: minutos por día, racha y semana. Sin Android, con tests. */
object ReglasEstadisticas {

    fun dia(instante: Long, zona: ZoneId): LocalDate = Instant.ofEpochMilli(instante).atZone(zona).toLocalDate()

    /** Minutos estudiados en cada uno de los últimos [dias] días (el último es hoy). */
    fun minutosPorDia(sesiones: List<Sesion>, hoy: LocalDate, zona: ZoneId, dias: Int = 7): List<Int> {
        val desde = hoy.minusDays((dias - 1).toLong())
        val porDia = sesiones.groupBy { dia(it.inicio, zona) }.mapValues { (_, s) -> s.sumOf { it.minutosEstudio } }
        return (0 until dias).map { porDia[desde.plusDays(it.toLong())] ?: 0 }
    }

    fun minutosDe(sesiones: List<Sesion>, dia: LocalDate, zona: ZoneId): Int =
        sesiones.filter { dia(it.inicio, zona) == dia }.sumOf { it.minutosEstudio }

    /** Minutos desde el lunes de esta semana. */
    fun minutosEstaSemana(sesiones: List<Sesion>, hoy: LocalDate, zona: ZoneId): Int {
        val lunes = hoy.minusDays((hoy.dayOfWeek.value - 1).toLong())
        return sesiones.filter { !dia(it.inicio, zona).isBefore(lunes) }.sumOf { it.minutosEstudio }
    }

    /**
     * Días seguidos estudiando hasta hoy. Si hoy aún no has estudiado, la racha de ayer sigue viva.
     */
    fun rachaActual(diasConEstudio: Set<LocalDate>, hoy: LocalDate): Int {
        var dia = if (hoy in diasConEstudio) hoy else hoy.minusDays(1)
        var racha = 0
        while (dia in diasConEstudio) {
            racha++
            dia = dia.minusDays(1)
        }
        return racha
    }

    /** La racha más larga de toda la historia. */
    fun mejorRacha(diasConEstudio: Set<LocalDate>): Int {
        var mejor = 0
        var actual = 0
        var anterior: LocalDate? = null
        for (dia in diasConEstudio.sorted()) {
            actual = if (anterior != null && dia == anterior.plusDays(1)) actual + 1 else 1
            mejor = maxOf(mejor, actual)
            anterior = dia
        }
        return mejor
    }

    fun diasConEstudio(sesiones: List<Sesion>, zona: ZoneId): Set<LocalDate> =
        sesiones.filter { it.minutosEstudio > 0 }.map { dia(it.inicio, zona) }.toSet()

    /** "1 h 25 min", "40 min" o "2 h". */
    fun formatoDuracion(minutos: Int): String {
        val h = minutos / 60
        val m = minutos % 60
        return when {
            h == 0 -> "$m min"
            m == 0 -> "$h h"
            else -> "$h h $m min"
        }
    }
}
