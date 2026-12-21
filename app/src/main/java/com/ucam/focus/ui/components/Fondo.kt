package com.ucam.focus.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.ucam.focus.ui.theme.LavandaPrincipal

@Composable
fun rememberFondo(): Int = 0

/** Fondo limpio Midnight & Lavender con un gradiente ambiental sutil. */
@Composable
fun FondoFoto(
    @DrawableRes imagen: Int = 0,
    modifier: Modifier = Modifier,
    apagado: Boolean = false,
    contenido: @Composable BoxScope.() -> Unit,
) {
    val base = MaterialTheme.colorScheme.background
    Box(modifier.fillMaxSize().background(base)) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LavandaPrincipal.copy(alpha = if (apagado) 0.04f else 0.08f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.08f),
                    radius = size.maxDimension * 0.65f,
                ),
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF6B58A6).copy(alpha = if (apagado) 0.02f else 0.05f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.15f, size.height * 0.85f),
                    radius = size.maxDimension * 0.60f,
                ),
            )
        }
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) {
            Box(Modifier.fillMaxSize()) {
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
                    contenido()
                }
            }
        }
    }
}
