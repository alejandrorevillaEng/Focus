package com.ucam.focus.di

import android.content.Context
import android.content.SharedPreferences
import android.hardware.SensorManager
import androidx.room.Room
import com.ucam.focus.data.local.AppDatabase
import com.ucam.focus.data.local.dao.AsignaturaDao
import com.ucam.focus.data.local.dao.SesionDao
import com.ucam.focus.data.local.dao.UsuarioDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Le explica a Hilt cómo crear lo que no se puede construir con @Inject constructor (Tema 3.2). */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "focus.db").build()

    @Provides fun provideUsuarioDao(db: AppDatabase): UsuarioDao = db.usuarioDao()
    @Provides fun provideAsignaturaDao(db: AppDatabase): AsignaturaDao = db.asignaturaDao()
    @Provides fun provideSesionDao(db: AppDatabase): SesionDao = db.sesionDao()

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences("focus_prefs", Context.MODE_PRIVATE)

    @Provides
    @Singleton
    fun provideSensorManager(@ApplicationContext context: Context): SensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
}
