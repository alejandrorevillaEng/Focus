package com.ucam.focus.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ucam.focus.ui.theme.Coral
import com.ucam.focus.ui.theme.SuperficieSecundaria
import com.ucam.focus.ui.theme.TextoPrincipal
import com.ucam.focus.ui.theme.TextoSecundario

/** Dock de navegación discreto con la paleta Midnight & Lavender. */
enum class Pestana { INICIO, PERFIL }

@Composable
fun BarraInferior(
    actual: Pestana,
    onInicio: () -> Unit,
    onEstudiar: () -> Unit,
    onPerfil: () -> Unit,
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
) {
    Cristal(modifier, forma = RoundedCornerShape(28.dp), oscuro = true) {
        val contenido: @Composable () -> Unit = {
            ElementoBarra(Icons.Rounded.Home, "Inicio", actual == Pestana.INICIO, onInicio)
            Row(
                Modifier
                    .padding(horizontal = 2.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Coral)
                    .clickable(onClick = onEstudiar)
                    .padding(horizontal = 18.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF1A1526), modifier = Modifier.size(17.dp))
                Text("Estudiar", color = Color(0xFF1A1526), style = MaterialTheme.typography.labelLarge)
            }
            ElementoBarra(Icons.Rounded.Person, "Perfil", actual == Pestana.PERFIL, onPerfil)
        }
        if (vertical) {
            Column(Modifier.padding(7.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) { contenido() }
        } else {
            Row(Modifier.padding(6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) { contenido() }
        }
    }
}

@Composable
private fun ElementoBarra(icono: androidx.compose.ui.graphics.vector.ImageVector, texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    val fondo by animateColorAsState(if (seleccionado) SuperficieSecundaria else Color.Transparent, label = "selección navegación")
    val tinte by animateColorAsState(if (seleccionado) Coral else TextoSecundario, label = "icono navegación")
    Column(
        Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(fondo)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(icono, contentDescription = texto, tint = tinte, modifier = Modifier.size(19.dp))
        Text(texto, color = tinte, style = MaterialTheme.typography.labelSmall)
    }
}
