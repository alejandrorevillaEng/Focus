package com.ucam.focus.data.local

import com.ucam.focus.data.local.dao.AsignaturaConTotal
import com.ucam.focus.data.local.entity.SesionEntity
import com.ucam.focus.data.local.entity.UsuarioEntity
import com.ucam.focus.domain.modelo.Asignatura
import com.ucam.focus.domain.modelo.IconoAsignatura
import com.ucam.focus.domain.modelo.Sesion
import com.ucam.focus.domain.modelo.Usuario

/** Pasan de las tablas de Room a los modelos que usa la interfaz. */

fun UsuarioEntity.toDomain() = Usuario(id = id, nombre = nombre, email = email)

fun AsignaturaConTotal.toDomain() = Asignatura(
    id = asignatura.id,
    nombre = asignatura.nombre,
    descripcion = asignatura.descripcion,
    icono = runCatching { IconoAsignatura.valueOf(asignatura.icono) }.getOrDefault(IconoAsignatura.CARPETA),
    objetivoSemanalMin = asignatura.objetivoSemanalMin,
    minutosTotales = minutosTotales,
)

fun SesionEntity.toDomain() = Sesion(
    id = id,
    asignaturaId = asignaturaId,
    inicio = inicio,
    fin = fin,
    minutosEstudio = minutosEstudio,
    pomodoros = pomodoros,
    interrupciones = interrupciones,
)
