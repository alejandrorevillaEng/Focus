package com.ucam.focus.ui.screens.ajustes

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.focus.domain.modelo.AjustesPomodoro
import com.ucam.focus.ui.components.BotonRedondo
import com.ucam.focus.ui.components.Cristal
import com.ucam.focus.ui.components.FondoFoto
import com.ucam.focus.ui.components.rememberFondo
import com.ucam.focus.ui.screens.perfil.PerfilViewModel
import com.ucam.focus.ui.theme.Blanco
import com.ucam.focus.ui.theme.Coral
import com.ucam.focus.ui.theme.LavandaClara
import com.ucam.focus.ui.theme.TextoSecundario

@Composable
fun AjustesPomodoroScreen(
    onVolver: () -> Unit,
    viewModel: PerfilViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val ajustes = estado.ajustes
    val insets = WindowInsets.safeDrawing.asPaddingValues()

    FondoFoto(rememberFondo()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = insets.calculateTopPadding() + 16.dp,
                    bottom = insets.calculateBottomPadding() + 40.dp,
                )
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            // Cabecera con icono grande centrado
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BotonRedondo(Icons.AutoMirrored.Rounded.ArrowBack, "Volver", onClick = onVolver)
                    Spacer(Modifier.weight(1f))
                }
                Box(
                    Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF332A4A)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = LavandaClara, modifier = Modifier.size(36.dp))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Ajustes de Pomodoro", style = MaterialTheme.typography.headlineMedium, color = Blanco, fontWeight = FontWeight.Bold)
                    Text(
                        "Personaliza la duración de tus sesiones de estudio y descanso.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextoSecundario,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Lista de Ajustes
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AjusteTarjetaItem(
                    icono = Icons.Rounded.CenterFocusStrong,
                    titulo = "Tiempo de estudio",
                    valor = ajustes.minEstudio,
                    paso = 5,
                    unidad = "min",
                    onCambio = { viewModel.cambiarAjustes(ajustes.copy(minEstudio = it)) },
                )
                AjusteTarjetaItem(
                    icono = Icons.Rounded.Coffee,
                    titulo = "Descanso corto",
                    valor = ajustes.minDescansoCorto,
                    paso = 1,
                    unidad = "min",
                    onCambio = { viewModel.cambiarAjustes(ajustes.copy(minDescansoCorto = it)) },
                )
                AjusteTarjetaItem(
                    icono = Icons.Rounded.Bedtime,
                    titulo = "Descanso largo",
                    valor = ajustes.minDescansoLargo,
                    paso = 5,
                    unidad = "min",
                    onCambio = { viewModel.cambiarAjustes(ajustes.copy(minDescansoLargo = it)) },
                )
                AjusteTarjetaItem(
                    icono = Icons.Rounded.Layers,
                    titulo = "Pomodoros hasta descanso largo",
                    valor = ajustes.pomodorosHastaLargo,
                    paso = 1,
                    unidad = "",
                    onCambio = { viewModel.cambiarAjustes(ajustes.copy(pomodorosHastaLargo = it)) },
                )
            }

            // Restablecer valores predeterminados
            if (ajustes != AjustesPomodoro()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = viewModel::restablecerAjustes)
                        .padding(vertical = 14.dp, horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Coral, modifier = Modifier.size(18.dp))
                    Text(
                        "Restablecer valores predeterminados",
                        color = Coral,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AjusteTarjetaItem(
    icono: ImageVector,
    titulo: String,
    valor: Int,
    paso: Int,
    unidad: String,
    onCambio: (Int) -> Unit,
) {
    Cristal(Modifier.fillMaxWidth(), forma = RoundedCornerShape(22.dp), oscuro = true) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF2E2742)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icono, contentDescription = null, tint = Coral, modifier = Modifier.size(20.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(titulo, color = Blanco, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BotonRedondo(Icons.Rounded.Remove, "Reducir $titulo", onClick = { onCambio(valor - paso) }, tamano = 36.dp)
                AnimatedContent(targetState = valor, label = "cambio valor ajuste") { num ->
                    Text(
                        text = if (unidad.isBlank()) "$num" else "$num $unidad",
                        color = Blanco,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(min = 54.dp),
                    )
                }
                BotonRedondo(Icons.Rounded.Add, "Aumentar $titulo", onClick = { onCambio(valor + paso) }, tamano = 36.dp)
            }
        }
    }
}
