package com.ucam.focus.data.repository

import com.ucam.focus.data.local.dao.SesionDao
import com.ucam.focus.data.local.entity.SesionEntity
import com.ucam.focus.data.local.toDomain
import com.ucam.focus.domain.modelo.Sesion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** Sesiones de estudio guardadas al terminar cada pomodoro. */
@Singleton
class SesionRepository @Inject constructor(private val dao: SesionDao) {

    fun sesionesDeAsignatura(asignaturaId: Long): Flow<List<Sesion>> =
        dao.observarDeAsignatura(asignaturaId).map { lista -> lista.map { it.toDomain() } }

    fun sesionesDeUsuario(usuarioId: Long): Flow<List<Sesion>> =
        dao.observarDeUsuario(usuarioId).map { lista -> lista.map { it.toDomain() } }

    suspend fun guardar(
        asignaturaId: Long,
        inicio: Long,
        fin: Long,
        minutosEstudio: Int,
        pomodoros: Int,
        interrupciones: Int,
    ): Long = dao.insertar(
        SesionEntity(
            asignaturaId = asignaturaId,
            inicio = inicio,
            fin = fin,
            minutosEstudio = minutosEstudio,
            pomodoros = pomodoros,
            interrupciones = interrupciones,
        ),
    )
}
