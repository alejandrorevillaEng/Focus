package com.ucam.focus.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ucam.focus.domain.reglas.ReglasEstadisticas
import com.ucam.focus.ui.theme.BarraVacia
import com.ucam.focus.ui.theme.Blanco
import com.ucam.focus.ui.theme.Figtree
import com.ucam.focus.ui.theme.Coral
import java.time.LocalDate
import java.time.format.TextStyle as EstiloFecha
import java.util.Locale

/**
 * Gráfico de barras de los últimos 7 días dibujado a mano con Canvas (Tema 3.3).
 * - Una barra por día; la de hoy en blanco entero y las demás más suaves.
 * - Encima de cada barra, los minutos; debajo, la inicial del día.
 * - Línea discontinua con la media de la semana.
 * - Las barras crecen desde abajo al abrir la pantalla.
 */
@Composable
fun GraficoSemana(minutos: List<Int>, hoy: LocalDate, modifier: Modifier = Modifier) {
    val medidor = rememberTextMeasurer()
    val crecer = remember { Animatable(0f) }
    LaunchedEffect(Unit) { crecer.animateTo(1f, tween(durationMillis = 700)) }

    val dias = minutos.indices.map { hoy.minusDays((minutos.size - 1 - it).toLong()) }
    val maximo = maxOf(minutos.maxOrNull() ?: 0, 30) // al menos media hora de escala
    val media = if (minutos.isEmpty()) 0f else minutos.sum().toFloat() / minutos.size
    val estiloDia = TextStyle(fontFamily = Figtree, color = Blanco.copy(alpha = 0.85f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    val estiloValor = TextStyle(fontFamily = Figtree, color = Blanco, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    val resumen = dias.zip(minutos).joinToString { (d, m) ->
        "${d.dayOfWeek.getDisplayName(EstiloFecha.FULL, Locale.forLanguageTag("es"))} ${ReglasEstadisticas.formatoDuracion(m)}"
    }

    Canvas(modifier.semantics { contentDescription = "Minutos de estudio de los últimos 7 días: $resumen" }) {
        if (minutos.isEmpty()) return@Canvas
        val altoEtiqueta = 22.dp.toPx()
        val altoValor = 18.dp.toPx()
        val altoUtil = size.height - altoEtiqueta - altoValor
        val hueco = size.width / minutos.size
        val ancho = hueco * 0.56f
        val radio = CornerRadius(8.dp.toPx())
        val base = altoValor + altoUtil

        // Media de la semana (se dibuja antes, para que quede detrás de las barras).
        if (media > 0f) {
            val y = base - altoUtil * media / maximo * crecer.value
            drawLine(
                color = Blanco.copy(alpha = 0.6f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx())),
            )
        }

        minutos.forEachIndexed { i, valor ->
            val x = i * hueco + (hueco - ancho) / 2
            val esHoy = i == minutos.lastIndex
            // Fondo de la barra (el "carril" vacío).
            drawRoundRect(BarraVacia, topLeft = Offset(x, altoValor), size = Size(ancho, altoUtil), cornerRadius = radio)
            if (valor > 0) {
                val alto = (altoUtil * valor / maximo * crecer.value).coerceAtLeast(ancho * 0.3f)
                drawRoundRect(
                    color = if (esHoy) Coral else Coral.copy(alpha = 0.68f),
                    topLeft = Offset(x, base - alto),
                    size = Size(ancho, alto),
                    cornerRadius = radio,
                )
                val texto = medidor.measure(etiquetaMinutos(valor), estiloValor)
                drawText(texto, topLeft = Offset(x + (ancho - texto.size.width) / 2, base - alto - texto.size.height - 2.dp.toPx()))
            } else {
                // Un pequeño punto de actividad hace que los días vacíos no parezcan
                // columnas rotas o deshabilitadas cuando la cuenta aún es nueva.
                drawRoundRect(
                    color = Coral.copy(alpha = 0.24f),
                    topLeft = Offset(x, base - 5.dp.toPx()),
                    size = Size(ancho, 5.dp.toPx()),
                    cornerRadius = CornerRadius(5.dp.toPx()),
                )
            }
            val inicial = dias[i].dayOfWeek.getDisplayName(EstiloFecha.NARROW, Locale.forLanguageTag("es")).uppercase()
            val etiqueta = medidor.measure(inicial, if (esHoy) estiloDia.copy(color = Blanco) else estiloDia)
            drawText(etiqueta, topLeft = Offset(x + (ancho - etiqueta.size.width) / 2, base + 6.dp.toPx()))
        }
    }
}

/** 50 → "50", 60 → "1h", 75 → "1h15". */
private fun etiquetaMinutos(minutos: Int): String = when {
    minutos < 60 -> "$minutos"
    minutos % 60 == 0 -> "${minutos / 60}h"
    else -> "${minutos / 60}h%02d".format(minutos % 60)
}
