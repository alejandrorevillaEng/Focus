package com.ucam.focus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ucam.focus.ui.theme.BarraVacia
import com.ucam.focus.ui.theme.Blanco
import com.ucam.focus.ui.theme.Tinta

/** Botón principal: píldora blanca con un círculo para el icono (Estudiar, Empezar a estudiar). */
@Composable
fun BotonBlanco(
    texto: String,
    icono: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    activado: Boolean = true,
) {
    Row(
        modifier
            .height(52.dp)
            .clip(RoundedCornerShape(50))
            .background(if (activado) Blanco else Blanco.copy(alpha = 0.5f))
            .clickable(enabled = activado, role = Role.Button, onClick = onClick)
            .padding(start = 6.dp, end = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(Tinta.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center,
        ) { Icon(icono, contentDescription = null, tint = Tinta, modifier = Modifier.size(20.dp)) }
        Text(texto, color = Tinta, style = MaterialTheme.typography.labelLarge)
    }
}

/** Botón redondo negro con icono blanco, como los del diseño de referencia. */
@Composable
fun BotonRedondo(
    icono: ImageVector,
    descripcion: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tamano: Dp = 44.dp,
    fondo: Color = Tinta,
    tinte: Color = Blanco,
) {
    Box(
        modifier
            .size(tamano)
            .clip(CircleShape)
            .background(fondo)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icono, contentDescription = descripcion, tint = tinte, modifier = Modifier.size(20.dp)) }
}

/** Círculo negro con icono, solo decorativo (no se puede pulsar). */
@Composable
fun IconoCirculo(icono: ImageVector, modifier: Modifier = Modifier, tamano: Dp = 44.dp) {
    Box(modifier.size(tamano).clip(CircleShape).background(Tinta), contentAlignment = Alignment.Center) {
        Icon(icono, contentDescription = null, tint = Blanco, modifier = Modifier.size(tamano * 0.5f))
    }
}

/**
 * Barritas de progreso: [total] rayitas y se rellenan en blanco según [progreso] (0 a 1).
 */
@Composable
fun Barritas(
    progreso: Float,
    modifier: Modifier = Modifier,
    total: Int = 20,
    alto: Dp = 14.dp,
) {
    val llenas = (progreso.coerceIn(0f, 1f) * total).toInt()
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(total) { i ->
            Box(
                Modifier
                    .weight(1f)
                    .height(alto)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (i < llenas) Blanco else BarraVacia),
            )
        }
    }
}
