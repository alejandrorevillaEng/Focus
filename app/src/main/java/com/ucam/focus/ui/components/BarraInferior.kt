package com.ucam.focus.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ucam.focus.ui.theme.Blanco
import com.ucam.focus.ui.theme.Tinta

enum class Pestana { INICIO, PERFIL }

/**
 * Barra de navegación flotante de cristal oscuro: Inicio, Estudiar (blanco) y Perfil.
 * @param vertical true en pantallas anchas: se convierte en un rail a la izquierda.
 */
@Composable
fun BarraInferior(
    actual: Pestana,
    onInicio: () -> Unit,
    onEstudiar: () -> Unit,
    onPerfil: () -> Unit,
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
) {
    Cristal(modifier, forma = RoundedCornerShape(40.dp), oscuro = true) {
        val botones: @Composable () -> Unit = {
            BotonRedondo(
                Icons.Rounded.Home,
                "Inicio",
                onClick = onInicio,
                fondo = if (actual == Pestana.INICIO) Blanco.copy(alpha = 0.22f) else Tinta,
            )
            if (vertical) {
                BotonRedondo(Icons.Rounded.PlayArrow, "Estudiar", onClick = onEstudiar, fondo = Blanco.copy(alpha = 0.9f))
            } else {
                BotonBlanco("Estudiar", Icons.Rounded.PlayArrow, onClick = onEstudiar, modifier = Modifier.padding(horizontal = 2.dp))
            }
            BotonRedondo(
                Icons.Rounded.Person,
                "Perfil",
                onClick = onPerfil,
                fondo = if (actual == Pestana.PERFIL) Blanco.copy(alpha = 0.22f) else Tinta,
            )
        }
        if (vertical) {
            Column(Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) { botones() }
        } else {
            Row(Modifier.padding(6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) { botones() }
        }
    }
}
