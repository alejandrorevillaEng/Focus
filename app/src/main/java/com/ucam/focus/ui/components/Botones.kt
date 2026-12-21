package com.ucam.focus.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import com.ucam.focus.ui.theme.Coral
import com.ucam.focus.ui.theme.FondoOscuro
import com.ucam.focus.ui.theme.SuperficieSecundaria
import com.ucam.focus.ui.theme.TextoPrincipal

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
            .height(54.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (activado) Coral else Coral.copy(alpha = 0.40f))
            .clickable(enabled = activado, role = Role.Button, onClick = onClick)
            .padding(start = 12.dp, end = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        Box(
            Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(FondoOscuro.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icono, contentDescription = null, tint = FondoOscuro, modifier = Modifier.size(20.dp))
        }
        Text(texto, color = FondoOscuro, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun BotonRedondo(
    icono: ImageVector,
    descripcion: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tamano: Dp = 44.dp,
    fondo: Color = SuperficieSecundaria,
    tinte: Color = TextoPrincipal,
) {
    Box(
        modifier.size(tamano).clip(CircleShape).background(fondo).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icono, contentDescription = descripcion, tint = tinte, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun IconoCirculo(icono: ImageVector, modifier: Modifier = Modifier, tamano: Dp = 44.dp) {
    Box(
        modifier.size(tamano).clip(RoundedCornerShape(14.dp)).background(SuperficieSecundaria),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icono, contentDescription = null, tint = Coral, modifier = Modifier.size(tamano * 0.48f))
    }
}

@Composable
fun Barritas(progreso: Float, modifier: Modifier = Modifier, total: Int = 20, alto: Dp = 8.dp) {
    val animado = animateFloatAsState(progreso.coerceIn(0f, 1f), tween(700), label = "progreso por segmentos").value
    val llenas = (animado * total).toInt()
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(total) { i ->
            Box(
                Modifier
                    .weight(1f)
                    .height(alto)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (i < llenas) Coral else BarraVacia),
            )
        }
    }
}
