package com.ucam.focus.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Tablas de Room (Tema 3.2): usuarios 1 ──< asignaturas 1 ──< sesiones */

@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["nombre"], unique = true), Index(value = ["email"], unique = true)],
)
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val email: String,
    /** La contraseña nunca se guarda en claro: hash PBKDF2 + sal. */
    val hashContrasena: String,
    val sal: String,
    val creadoEn: Long,
)

@Entity(
    tableName = "asignaturas",
    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("usuarioId")],
)
data class AsignaturaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val usuarioId: Long,
    val nombre: String,
    val descripcion: String,
    /** Nombre del enum IconoAsignatura. */
    val icono: String,
    val objetivoSemanalMin: Int,
    val creadaEn: Long,
)

@Entity(
    tableName = "sesiones",
    foreignKeys = [
        ForeignKey(
            entity = AsignaturaEntity::class,
            parentColumns = ["id"],
            childColumns = ["asignaturaId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("asignaturaId")],
)
data class SesionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val asignaturaId: Long,
    val inicio: Long,
    val fin: Long,
    val minutosEstudio: Int,
    val pomodoros: Int,
    /** Veces que se levantó el móvil mientras se estudiaba. */
    val interrupciones: Int,
)
