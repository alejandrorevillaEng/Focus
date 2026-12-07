package com.ucam.focus.ui.components

import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.ucam.focus.ui.theme.Blanco
import com.ucam.focus.ui.theme.BordeCristal
import com.ucam.focus.ui.theme.BordeCristalOscuro
import com.ucam.focus.ui.theme.CristalClaro
import com.ucam.focus.ui.theme.CristalOscuro
import kotlin.math.roundToInt

/** Lo que necesita un panel de cristal para "ver" la foto que tiene detrás. */
private data class InfoFondo(@param:DrawableRes val imagen: Int, val ancho: Int, val alto: Int, val apagado: Boolean)

private val LocalFondo = staticCompositionLocalOf<InfoFondo?> { null }

/** El desenfoque real (Modifier.blur) solo existe a partir de Android 12. */
private val hayDesenfoque = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

private fun filtroApagado(): ColorFilter =
    ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.45f) })

/**
 * Foto a pantalla completa con un velo degradado encima para que el texto blanco se lea.
 * Los paneles [Cristal] que vayan dentro desenfocan esta misma foto.
 * @param apagado true en la pausa: la foto pierde color.
 */
@Composable
fun FondoFoto(
    @DrawableRes imagen: Int,
    modifier: Modifier = Modifier,
    apagado: Boolean = false,
    contenido: @Composable BoxScope.() -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        Image(
            painter = painterResource(imagen),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = if (apagado) filtroApagado() else null,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0x590A0E18),
                        0.3f to Color(0x000A0E18),
                        0.6f to Color(0x140A0E18),
                        1f to Color(0x990A0E18),
                    ),
                ),
        )
        val info = InfoFondo(imagen, constraints.maxWidth, constraints.maxHeight, apagado)
        // Todo lo que va sobre la foto se escribe en blanco.
        CompositionLocalProvider(LocalFondo provides info, LocalContentColor provides Blanco) {
            contenido()
        }
    }
}

/**
 * Panel de cristal esmerilado.
 * Truco: dibuja la foto de fondo otra vez, desenfocada y desplazada justo a su posición,
 * así parece que el panel deja ver lo que hay detrás. Sin Android 12 queda un cristal más opaco.
 */
@Composable
fun Cristal(
    modifier: Modifier = Modifier,
    forma: Shape = RoundedCornerShape(24.dp),
    oscuro: Boolean = false,
    onClick: (() -> Unit)? = null,
    contenido: @Composable BoxScope.() -> Unit,
) {
    val fondo = LocalFondo.current
    var posicion by remember { mutableStateOf(Offset.Zero) }
    val tinte = when {
        oscuro && hayDesenfoque -> CristalOscuro
        oscuro -> Color(0xB30A0E18)
        hayDesenfoque -> CristalClaro
        else -> Color(0x4DFFFFFF)
    }
    Box(
        modifier
            .onGloballyPositioned { posicion = it.positionInRoot() }
            .clip(forma)
            .border(1.dp, if (oscuro) BordeCristalOscuro else BordeCristal, forma)
            // El clic va después del recorte para que el efecto al pulsar respete las esquinas.
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier),
    ) {
        if (fondo != null && hayDesenfoque) {
            Box(
                Modifier
                    .matchParentSize()
                    .layout { medible, limites ->
                        val foto = medible.measure(Constraints.fixed(fondo.ancho, fondo.alto))
                        layout(limites.maxWidth, limites.maxHeight) {
                            foto.place(-posicion.x.roundToInt(), -posicion.y.roundToInt())
                        }
                    },
            ) {
                Image(
                    painter = painterResource(fondo.imagen),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    colorFilter = if (fondo.apagado) filtroApagado() else null,
                    modifier = Modifier.fillMaxSize().blur(28.dp),
                )
            }
        }
        Box(Modifier.matchParentSize().background(tinte))
        contenido()
    }
}
