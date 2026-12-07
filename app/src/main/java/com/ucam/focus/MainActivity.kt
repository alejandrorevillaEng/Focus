package com.ucam.focus

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.ucam.focus.ui.navigation.NavigationWrapper
import com.ucam.focus.ui.theme.FocusTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // Iconos de la barra de estado en blanco: la app siempre va sobre una foto.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            // Tamaño de ventana para el diseño adaptativo (Compact, Medium, Expanded)
            val windowSizeClass = calculateWindowSizeClass(this)
            val sesionIniciada by viewModel.sesionIniciada.collectAsStateWithLifecycle()
            FocusTheme {
                NavigationWrapper(sesionIniciada = sesionIniciada, windowSizeClass = windowSizeClass)
            }
        }
    }
}
