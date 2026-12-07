package com.ucam.focus.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.ucam.focus.data.local.entity.AsignaturaEntity
import com.ucam.focus.data.local.entity.SesionEntity
import com.ucam.focus.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.Flow

/** DAOs (Tema 3.2): las lecturas devuelven Flow para que la UI se actualice sola. */

@Dao
interface UsuarioDao {
    @Insert
    suspend fun insertar(usuario: UsuarioEntity): Long

    @Query("SELECT * FROM usuarios WHERE nombre = :nombre LIMIT 1")
    suspend fun buscarPorNombre(nombre: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE email = :email LIMIT 1")
    suspend fun buscarPorEmail(email: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE id = :id")
    fun observarPorId(id: Long): Flow<UsuarioEntity?>

    @Query("DELETE FROM usuarios WHERE id = :id")
    suspend fun eliminar(id: Long)
}

/** Asignatura con la suma de minutos de todas sus sesiones. */
data class AsignaturaConTotal(
    @Embedded val asignatura: AsignaturaEntity,
    val minutosTotales: Int,
)

@Dao
interface AsignaturaDao {
    @Insert
    suspend fun insertar(asignatura: AsignaturaEntity): Long

    @Update
    suspend fun actualizar(asignatura: AsignaturaEntity)

    @Delete
    suspend fun eliminar(asignatura: AsignaturaEntity)

    @Query(
        """
        SELECT a.*, COALESCE(SUM(s.minutosEstudio), 0) AS minutosTotales
        FROM asignaturas a LEFT JOIN sesiones s ON s.asignaturaId = a.id
        WHERE a.usuarioId = :usuarioId
        GROUP BY a.id
        ORDER BY a.creadaEn
        """,
    )
    fun observarDeUsuario(usuarioId: Long): Flow<List<AsignaturaConTotal>>

    @Query(
        """
        SELECT a.*, COALESCE(SUM(s.minutosEstudio), 0) AS minutosTotales
        FROM asignaturas a LEFT JOIN sesiones s ON s.asignaturaId = a.id
        WHERE a.id = :id
        GROUP BY a.id
        """,
    )
    fun observarPorId(id: Long): Flow<AsignaturaConTotal?>

    @Query("SELECT * FROM asignaturas WHERE id = :id")
    suspend fun buscarPorId(id: Long): AsignaturaEntity?
}

@Dao
interface SesionDao {
    @Insert
    suspend fun insertar(sesion: SesionEntity): Long

    @Query("SELECT * FROM sesiones WHERE asignaturaId = :asignaturaId ORDER BY inicio DESC")
    fun observarDeAsignatura(asignaturaId: Long): Flow<List<SesionEntity>>

    /** Todas las sesiones de un usuario (para racha, gráfico y minutos de hoy). */
    @Query(
        """
        SELECT s.* FROM sesiones s
        INNER JOIN asignaturas a ON s.asignaturaId = a.id
        WHERE a.usuarioId = :usuarioId
        ORDER BY s.inicio
        """,
    )
    fun observarDeUsuario(usuarioId: Long): Flow<List<SesionEntity>>
}
