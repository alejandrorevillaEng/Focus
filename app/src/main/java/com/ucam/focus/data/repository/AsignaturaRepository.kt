package com.ucam.focus.data.repository

import com.ucam.focus.data.local.dao.AsignaturaDao
import com.ucam.focus.data.local.entity.AsignaturaEntity
import com.ucam.focus.data.local.toDomain
import com.ucam.focus.domain.modelo.Asignatura
import com.ucam.focus.domain.modelo.IconoAsignatura
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** Crear, leer, editar y borrar asignaturas. */
@Singleton
class AsignaturaRepository @Inject constructor(private val dao: AsignaturaDao) {

    fun asignaturasDe(usuarioId: Long): Flow<List<Asignatura>> =
        dao.observarDeUsuario(usuarioId).map { lista -> lista.map { it.toDomain() } }

    fun asignatura(id: Long): Flow<Asignatura?> = dao.observarPorId(id).map { it?.toDomain() }

    suspend fun crear(
        usuarioId: Long,
        nombre: String,
        descripcion: String,
        icono: IconoAsignatura,
        objetivoSemanalMin: Int,
    ): Long = dao.insertar(
        AsignaturaEntity(
            usuarioId = usuarioId,
            nombre = nombre.trim(),
            descripcion = descripcion.trim(),
            icono = icono.name,
            objetivoSemanalMin = objetivoSemanalMin,
            creadaEn = System.currentTimeMillis(),
        ),
    )

    suspend fun editar(id: Long, nombre: String, descripcion: String, icono: IconoAsignatura, objetivoSemanalMin: Int) {
        val actual = dao.buscarPorId(id) ?: return
        dao.actualizar(
            actual.copy(
                nombre = nombre.trim(),
                descripcion = descripcion.trim(),
                icono = icono.name,
                objetivoSemanalMin = objetivoSemanalMin,
            ),
        )
    }

    /** Borra la asignatura y, en cascada, todas sus sesiones. */
    suspend fun eliminar(id: Long) {
        dao.buscarPorId(id)?.let { dao.eliminar(it) }
    }
}
