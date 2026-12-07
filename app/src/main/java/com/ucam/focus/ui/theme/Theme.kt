package com.ucam.focus.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** Colores del diseño decidido: todo en blanco sobre cristal, tinta casi negra y coral para avisos. */
val Blanco = Color(0xFFFFFFFF)
val Tinta = Color(0xFF0B0F18)
val Coral = Color(0xFFFF8A8A)

/** Cristal claro y oscuro: blanco o tinta con transparencia, más un borde blanco suave. */
val CristalClaro = Color(0x29FFFFFF)
val CristalOscuro = Color(0x610A0E18)
val BordeCristal = Color(0x52FFFFFF)
val BordeCristalOscuro = Color(0x24FFFFFF)

/** Barritas de progreso sin rellenar. */
val BarraVacia = Color(0x470A0E18)

/**
 * La app siempre va sobre una foto, así que el esquema es oscuro:
 * texto blanco y botones principales blancos con texto en tinta.
 */
private val Esquema = darkColorScheme(
    primary = Blanco,
    onPrimary = Tinta,
    primaryContainer = CristalClaro,
    onPrimaryContainer = Blanco,
    secondary = Blanco,
    onSecondary = Tinta,
    background = Tinta,
    onBackground = Blanco,
    surface = Tinta,
    onSurface = Blanco,
    surfaceVariant = CristalOscuro,
    onSurfaceVariant = Color(0xD9FFFFFF),
    surfaceContainerHigh = Color(0xFF1A2030),
    outline = BordeCristal,
    error = Coral,
    onError = Tinta,
)

/** Números grandes (reloj, horas) con más peso y letras más juntas. */
private val Tipografia = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 76.sp, letterSpacing = (-0.04).em),
        displayMedium = displayMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 60.sp, letterSpacing = (-0.04).em),
        headlineMedium = headlineMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.02).em),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelLarge = labelLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
    )
}

/** Estilo para cifras sueltas dentro de tarjetas (12,5 h, 31…). */
val Cifra = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, letterSpacing = (-0.02).em)

@Composable
fun FocusTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Esquema, typography = Tipografia, content = content)
}
