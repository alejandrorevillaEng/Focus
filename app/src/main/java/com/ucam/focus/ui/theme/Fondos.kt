package com.ucam.focus.ui.theme

import androidx.annotation.DrawableRes
import com.ucam.focus.R

/** Fotos del cielo (Unsplash) agrupadas por momento del día. */
private val amanecer = listOf(
    R.drawable.fondo_amanecer_1, R.drawable.fondo_amanecer_2, R.drawable.fondo_amanecer_4,
    R.drawable.fondo_amanecer_5, R.drawable.fondo_amanecer_6,
)
private val dia = listOf(R.drawable.fondo_dia_1, R.drawable.fondo_dia_2, R.drawable.fondo_dia_6, R.drawable.fondo_dia_8)
private val atardecer = listOf(R.drawable.fondo_atardecer_1, R.drawable.fondo_atardecer_3, R.drawable.fondo_atardecer_5)
private val noche = listOf(R.drawable.fondo_noche_3, R.drawable.fondo_noche_5, R.drawable.fondo_noche_6, R.drawable.fondo_noche_7)

/**
 * Elige la foto de fondo según la hora (0-23).
 * Dentro de cada grupo cambia cada día, pero durante el mismo día se queda la misma.
 */
@DrawableRes
fun fondoDelMomento(hora: Int, diaDelAno: Int): Int {
    val grupo = when (hora) {
        in 6..8 -> amanecer
        in 9..17 -> dia
        in 18..20 -> atardecer
        else -> noche
    }
    return grupo[diaDelAno % grupo.size]
}
