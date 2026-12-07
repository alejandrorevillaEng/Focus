package com.ucam.focus.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ucam.focus.data.local.dao.AsignaturaDao
import com.ucam.focus.data.local.dao.SesionDao
import com.ucam.focus.data.local.dao.UsuarioDao
import com.ucam.focus.data.local.entity.AsignaturaEntity
import com.ucam.focus.data.local.entity.SesionEntity
import com.ucam.focus.data.local.entity.UsuarioEntity

@Database(
    entities = [UsuarioEntity::class, AsignaturaEntity::class, SesionEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun asignaturaDao(): AsignaturaDao
    abstract fun sesionDao(): SesionDao
}
