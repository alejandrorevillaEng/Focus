package com.ucam.focus.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ucam.focus.domain.reglas.ReglasEstadisticas
import com.ucam.focus.ui.theme.Blanco
import com.ucam.focus.ui.theme.Coral
import com.ucam.focus.ui.theme.Figtree
import com.ucam.focus.ui.theme.TextoSecundario
import java.time.LocalDate
import java.time.format.TextStyle as EstiloFecha
import java.util.Locale

/**
 * Gráfico de línea curvo suave (Spline / Bézier) con gradiente de relleno lavanda,
 * calcado de la referencia original Midnight & Lavender.
 */
@Composable
fun GraficoLineaCurva(minutos: List<Int>, hoy: LocalDate, modifier: Modifier = Modifier) {
    val medidor = rememberTextMeasurer()
    val crecer = remember { Animatable(0f) }
    LaunchedEffect(Unit) { crecer.animateTo(1f, tween(durationMillis = 850)) }

    val dias = minutos.indices.map { hoy.minusDays((minutos.size - 1 - it).toLong()) }
    val maximo = maxOf(minutos.maxOrNull() ?: 0, 60) // al menos 1 hora de escala para la curva
    val estiloDia = TextStyle(fontFamily = Figtree, color = TextoSecundario, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    val estiloValor = TextStyle(fontFamily = Figtree, color = Blanco, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    val resumen = dias.zip(minutos).joinToString { (d, m) ->
        "${d.dayOfWeek.getDisplayName(EstiloFecha.FULL, Locale.forLanguageTag("es"))} ${ReglasEstadisticas.formatoDuracion(m)}"
    }

    Canvas(modifier.semantics { contentDescription = "Gráfico de actividad de los últimos 7 días: $resumen" }) {
        if (minutos.isEmpty()) return@Canvas

        val paddingBottom = 26.dp.toPx()
        val paddingTop = 18.dp.toPx()
        val altoUtil = size.height - paddingBottom - paddingTop
        val pasoX = if (minutos.size > 1) size.width / (minutos.size - 1) else size.width

        val puntos = minutos.mapIndexed { i, valor ->
            val x = i * pasoX
            val normalizado = (valor.toFloat() / maximo).coerceIn(0f, 1f)
            val y = paddingTop + altoUtil * (1f - normalizado * crecer.value)
            Offset(x, y)
        }

        // Construir la curva suave (Cubic Bezier Spline)
        val pathLinea = Path()
        val pathRelleno = Path()

        if (puntos.isNotEmpty()) {
            pathLinea.moveTo(puntos[0].x, puntos[0].y)
            pathRelleno.moveTo(puntos[0].x, size.height - paddingBottom)
            pathRelleno.lineTo(puntos[0].x, puntos[0].y)

            for (i in 0 until puntos.size - 1) {
                val p0 = puntos[i]
                val p1 = puntos[i + 1]
                val puntoMedioX = (p0.x + p1.x) / 2f
                pathLinea.cubicTo(puntoMedioX, p0.y, puntoMedioX, p1.y, p1.x, p1.y)
                pathRelleno.cubicTo(puntoMedioX, p0.y, puntoMedioX, p1.y, p1.x, p1.y)
            }

            val ultimoPunto = puntos.last()
            pathRelleno.lineTo(ultimoPunto.x, size.height - paddingBottom)
            pathRelleno.close()
        }

        // Dibujar gradiente de relleno inferior
        drawPath(
            path = pathRelleno,
            brush = Brush.verticalGradient(
                colors = listOf(Coral.copy(alpha = 0.38f * crecer.value), Coral.copy(alpha = 0.02f), Color.Transparent),
                startY = paddingTop,
                endY = size.height - paddingBottom,
            ),
        )

        // Dibujar línea principal lavanda
        drawPath(
            path = pathLinea,
            color = Coral,
            style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round),
        )

        // Dibujar puntos de actividad y etiquetas inferiores
        puntos.forEachIndexed { i, punto ->
            val valor = minutos[i]
            val esHoy = i == minutos.lastIndex

            // Nodo circular de actividad
            if (valor > 0 || esHoy) {
                drawCircle(color = Coral.copy(alpha = 0.30f), radius = 8.dp.toPx(), center = punto)
                drawCircle(color = if (esHoy) Blanco else Coral, radius = 4.dp.toPx(), center = punto)
            }

            // Etiqueta de valor encima del punto si hay actividad
            if (valor > 0) {
                val textoValor = medidor.measure(etiquetaMinutos(valor), estiloValor)
                drawText(textoValor, topLeft = Offset(punto.x - textoValor.size.width / 2f, punto.y - textoValor.size.height - 6.dp.toPx()))
            }

            // Etiqueta del día en la parte inferior (L, M, X...)
            val inicial = dias[i].dayOfWeek.getDisplayName(EstiloFecha.NARROW, Locale.forLanguageTag("es")).uppercase()
            val etiquetaDia = medidor.measure(inicial, if (esHoy) estiloDia.copy(color = Blanco, fontWeight = FontWeight.Bold) else estiloDia)
            drawText(etiquetaDia, topLeft = Offset(punto.x - etiquetaDia.size.width / 2f, size.height - paddingBottom + 6.dp.toPx()))
        }
    }
}

private fun etiquetaMinutos(minutos: Int): String = when {
    minutos < 60 -> "$minutos"
    minutos % 60 == 0 -> "${minutos / 60}h"
    else -> "${minutos / 60}h%02d".format(minutos % 60)
}
