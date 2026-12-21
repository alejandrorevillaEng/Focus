package com.ucam.focus.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

// Midnight & Lavender Design System Palette
val FondoOscuro = Color(0xFF111019)
val FondoSecundario = Color(0xFF171522)
val SuperficiePrincipal = Color(0xFF211E2E)
val SuperficieSecundaria = Color(0xFF292538)
val LavandaPrincipal = Color(0xFFB49AEF)
val LavandaSecundaria = Color(0xFF9279CE)
val LavandaSuave = Color(0xFFD1C2F5)
val TextoPrincipal = Color(0xFFF5F2FA)
val TextoSecundario = Color(0xFFAAA5B8)
val Divisores = Color(0xFF373246)
val BarraVacia = Color(0xFF393449)

// Historical color aliases maintained for wide project compatibility
val Blanco = TextoPrincipal
val Tinta = FondoOscuro
val Coral = LavandaPrincipal
val CoralSuave = LavandaSuave
val CristalClaro = SuperficieSecundaria
val CristalOscuro = SuperficiePrincipal
val BordeCristal = Divisores
val BordeCristalOscuro = Color(0xFF2D293B)
val VerdeDescanso = Color(0xFF9279CE)
val LavandaProfunda = LavandaSecundaria
val SuperficieElevada = Color(0xFF2E293F)
val LavandaClara = LavandaSuave

private val Esquema = darkColorScheme(
    primary = LavandaPrincipal,
    onPrimary = Color(0xFF1A1526),
    primaryContainer = SuperficieSecundaria,
    onPrimaryContainer = LavandaSuave,
    secondary = LavandaSecundaria,
    onSecondary = Color(0xFF181324),
    secondaryContainer = Color(0xFF2A243D),
    onSecondaryContainer = LavandaSuave,
    background = FondoOscuro,
    onBackground = TextoPrincipal,
    surface = SuperficiePrincipal,
    onSurface = TextoPrincipal,
    surfaceVariant = SuperficieSecundaria,
    onSurfaceVariant = TextoSecundario,
    surfaceContainer = SuperficiePrincipal,
    surfaceContainerHigh = SuperficieElevada,
    outline = Divisores,
    outlineVariant = Color(0xFF2D293B),
    error = Color(0xFFE28B9B),
    onError = Color(0xFF2B161B),
)

val Bricolage = FontFamily.SansSerif
val Figtree = FontFamily.SansSerif

private val Tipografia = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 64.sp, letterSpacing = (-0.05).em, lineHeight = 66.sp),
        displayMedium = displayMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 38.sp, letterSpacing = (-0.04).em),
        displaySmall = displaySmall.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 30.sp, letterSpacing = (-0.03).em),
        headlineLarge = headlineLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 28.sp, letterSpacing = (-0.03).em),
        headlineMedium = headlineMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 24.sp, letterSpacing = (-0.025).em),
        headlineSmall = headlineSmall.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, letterSpacing = (-0.02).em),
        titleLarge = titleLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, letterSpacing = (-0.015).em),
        titleMedium = titleMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
        titleSmall = titleSmall.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 14.sp),
        bodyLarge = bodyLarge.copy(fontFamily = FontFamily.SansSerif, fontSize = 16.sp, lineHeight = 23.sp),
        bodyMedium = bodyMedium.copy(fontFamily = FontFamily.SansSerif, fontSize = 14.sp, lineHeight = 20.sp),
        bodySmall = bodySmall.copy(fontFamily = FontFamily.SansSerif, fontSize = 13.sp, lineHeight = 17.sp),
        labelLarge = labelLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
        labelMedium = labelMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 12.sp),
        labelSmall = labelSmall.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 0.08.em),
    )
}

val Cifra = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 22.sp, letterSpacing = (-0.02).em)

@Composable
fun FocusTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Esquema, typography = Tipografia, content = content)
}
