package com.ucam.focus

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Punto de entrada de la app. @HiltAndroidApp arranca la inyección de dependencias (Tema 3.2). */
@HiltAndroidApp
class FocusApp : Application()
