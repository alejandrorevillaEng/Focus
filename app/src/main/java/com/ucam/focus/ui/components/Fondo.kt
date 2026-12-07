package com.ucam.focus.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.ucam.focus.ui.theme.fondoDelMomento
import java.time.LocalDateTime

/** Foto del cielo que toca ahora mismo (amanecer, día, atardecer o noche). */
@Composable
fun rememberFondo(): Int = remember {
    val ahora = LocalDateTime.now()
    fondoDelMomento(ahora.hour, ahora.dayOfYear)
}
