package com.ucam.focus

import android.app.Application
import com.ucam.focus.avisos.Avisos
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/** Punto de entrada de la app. @HiltAndroidApp arranca la inyección de dependencias (Tema 3.2). */
@HiltAndroidApp
class FocusApp : Application() {

    @Inject lateinit var avisos: Avisos

    override fun onCreate() {
        super.onCreate()
        avisos.crearCanal()
    }
}
