package com.ucam.focus.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.ucam.focus.R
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

/**
 * Letras (res/font, licencia OFL):
 * - Bricolage Grotesque para títulos y números grandes.
 * - Figtree para el texto normal, botones y etiquetas.
 * Son fuentes variables: un solo archivo con todos los grosores. Cada Font elige el suyo.
 */
private val Pesos = listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold, FontWeight.ExtraBold)

@OptIn(ExperimentalTextApi::class)
private fun variable(fuente: Int, peso: FontWeight) =
    Font(fuente, weight = peso, variationSettings = FontVariation.Settings(FontVariation.weight(peso.weight)))

val Bricolage = FontFamily(Pesos.map { variable(R.font.bricolage_grotesque, it) })
val Figtree = FontFamily(Pesos.map { variable(R.font.figtree, it) })

/** Títulos y números grandes en Bricolage, con más peso y letras más juntas; el resto en Figtree. */
private val Tipografia = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 76.sp, letterSpacing = (-0.03).em),
        displayMedium = displayMedium.copy(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 60.sp, letterSpacing = (-0.03).em),
        displaySmall = displaySmall.copy(fontFamily = Bricolage, fontWeight = FontWeight.Bold),
        headlineLarge = headlineLarge.copy(fontFamily = Bricolage, fontWeight = FontWeight.Bold),
        headlineMedium = headlineMedium.copy(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.02).em),
        headlineSmall = headlineSmall.copy(fontFamily = Bricolage, fontWeight = FontWeight.Bold),
        titleLarge = titleLarge.copy(fontFamily = Bricolage, fontWeight = FontWeight.SemiBold),
        titleMedium = titleMedium.copy(fontFamily = Figtree, fontWeight = FontWeight.SemiBold),
        titleSmall = titleSmall.copy(fontFamily = Figtree, fontWeight = FontWeight.SemiBold),
        bodyLarge = bodyLarge.copy(fontFamily = Figtree),
        bodyMedium = bodyMedium.copy(fontFamily = Figtree),
        bodySmall = bodySmall.copy(fontFamily = Figtree),
        labelLarge = labelLarge.copy(fontFamily = Figtree, fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
        labelMedium = labelMedium.copy(fontFamily = Figtree, fontWeight = FontWeight.SemiBold),
        labelSmall = labelSmall.copy(fontFamily = Figtree, fontWeight = FontWeight.SemiBold),
    )
}

/** Estilo para cifras sueltas dentro de tarjetas (12,5 h, 31…). */
val Cifra = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, letterSpacing = (-0.02).em)

@Composable
fun FocusTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Esquema, typography = Tipografia, content = content)
}
