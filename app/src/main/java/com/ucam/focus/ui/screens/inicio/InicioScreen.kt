package com.ucam.focus.ui.screens.inicio

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.focus.domain.reglas.ReglasEstadisticas
import com.ucam.focus.ui.components.AsignaturaDialog
import com.ucam.focus.ui.components.BarraInferior
import com.ucam.focus.ui.components.Barritas
import com.ucam.focus.ui.components.Cristal
import com.ucam.focus.ui.components.FondoFoto
import com.ucam.focus.ui.components.Pestana
import com.ucam.focus.ui.components.rememberFondo
import com.ucam.focus.ui.components.vector
import com.ucam.focus.ui.theme.Blanco
import com.ucam.focus.ui.theme.Coral
import com.ucam.focus.ui.theme.LavandaClara
import com.ucam.focus.ui.theme.SuperficieSecundaria
import com.ucam.focus.ui.theme.TextoSecundario
import com.ucam.focus.ui.theme.Tinta
import java.time.LocalTime

@Composable
fun InicioScreen(
    columnas: Int,
    usarRail: Boolean,
    abrirDialogoInicial: Boolean = false,
    onAbrirAsignatura: (Long) -> Unit,
    onEstudiar: (Long) -> Unit,
    onAbrirPerfil: () -> Unit,
    viewModel: InicioViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var creando by rememberSaveable { mutableStateOf(false) }
    var mostrandoNotificaciones by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(abrirDialogoInicial) { if (abrirDialogoInicial) creando = true }
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val span = columnas.coerceAtLeast(1)

    FondoFoto(rememberFondo()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(span),
            contentPadding = PaddingValues(
                start = if (usarRail) 104.dp else 20.dp,
                end = 20.dp,
                top = insets.calculateTopPadding() + 16.dp,
                bottom = insets.calculateBottomPadding() + if (usarRail) 30.dp else 145.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(span = { GridItemSpan(span) }) { Cabecera(estado.nombre, onAbrirPerfil) { mostrandoNotificaciones = true } }
            item(span = { GridItemSpan(span) }) { ResumenHero(estado) }
            item(span = { GridItemSpan(span) }) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    TarjetaRacha(
                        icono = Icons.Rounded.Whatshot,
                        valor = "${estado.racha}",
                        etiqueta = if (estado.racha == 1) "día seguido" else "días seguidos",
                        modifier = Modifier.weight(1f),
                    )
                    TarjetaRacha(
                        icono = Icons.Rounded.EmojiEvents,
                        valor = "${estado.mejorRacha}",
                        etiqueta = "días récord",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            if (estado.objetivoSemana > 0) {
                item(span = { GridItemSpan(span) }) { ProgresoSemanal(estado) }
            }
            item(span = { GridItemSpan(span) }) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Mis asignaturas", style = MaterialTheme.typography.titleLarge, color = Blanco)
                        Text("Un espacio para cada objetivo.", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                    }
                    Box(
                        Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Coral)
                            .clickable { creando = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Añadir asignatura", tint = Color(0xFF1B142A), modifier = Modifier.size(22.dp))
                    }
                }
            }
            if (!estado.cargando && estado.asignaturas.isEmpty()) {
                item(span = { GridItemSpan(span) }) { EstadoVacio(onCrear = { creando = true }) }
            }
            items(estado.asignaturas, key = { it.asignatura.id }) { item ->
                TarjetaAsignaturaItem(
                    nombre = item.asignatura.nombre,
                    icono = item.asignatura.icono,
                    minutosTotales = item.asignatura.minutosTotales,
                    minutosSemana = (item.progresoSemana * item.asignatura.objetivoSemanalMin).toInt(),
                    onClick = { onAbrirAsignatura(item.asignatura.id) },
                )
            }
            item(span = { GridItemSpan(span) }) { Spacer(Modifier.height(30.dp)) }
        }
        val estudiar = { estado.ultimaAsignaturaId?.let(onEstudiar) ?: run { creando = true } }
        BarraInferior(
            actual = Pestana.INICIO,
            onInicio = {},
            onEstudiar = estudiar,
            onPerfil = onAbrirPerfil,
            vertical = usarRail,
            modifier = Modifier
                .align(if (usarRail) Alignment.CenterStart else Alignment.BottomCenter)
                .padding(insets)
                .padding(14.dp),
        )
    }

    if (creando) AsignaturaDialog(
        inicial = null,
        onGuardar = { viewModel.crearAsignatura(it); creando = false },
        onCancelar = { creando = false },
    )

    if (mostrandoNotificaciones) {
        AlertDialog(
            onDismissRequest = { mostrandoNotificaciones = false },
            containerColor = Tinta.copy(alpha = 0.96f),
            shape = RoundedCornerShape(28.dp),
            title = { Text("Notificaciones y avisos", color = Blanco) },
            text = { Text("Tus rachas y avisos de pomodoro están al día. Recibirás alertas y recordatorios al completar cada sesión o fase de descanso.", color = TextoSecundario) },
            confirmButton = {
                TextButton(onClick = { mostrandoNotificaciones = false }) { Text("Entendido", color = Coral) }
            },
        )
    }
}

@Composable
private fun Cabecera(nombre: String, onAbrirPerfil: () -> Unit, onAbrirNotificaciones: () -> Unit) {
    val saludo = when (LocalTime.now().hour) {
        in 6..13 -> "Buenos días"
        in 14..20 -> "Buenas tardes"
        else -> "Buenas noches"
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Focus", style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SuperficieSecundaria)
                        .clickable(onClick = onAbrirNotificaciones),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Notifications, contentDescription = "Notificaciones", tint = Blanco, modifier = Modifier.size(20.dp))
                }
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SuperficieSecundaria)
                        .clickable(onClick = onAbrirPerfil),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(nombre.take(1).uppercase().ifEmpty { "A" }, style = MaterialTheme.typography.titleMedium, color = LavandaClara)
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(saludo + if (nombre.isNotBlank()) ", $nombre" else "", style = MaterialTheme.typography.titleMedium, color = TextoSecundario)
            Text("Haz que hoy cuente.", style = MaterialTheme.typography.headlineMedium, color = Blanco)
        }
    }
}

@Composable
private fun ResumenHero(estado: InicioEstado) {
    val horas = estado.minutosHoy / 60
    val minutos = estado.minutosHoy % 60

    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF7254C2), Color(0xFF977CE5)),
                ),
            )
            .padding(22.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.School, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("TIEMPO DE ESTUDIO", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(if (horas > 0) "${horas} h ${minutos}" else "$minutos", style = MaterialTheme.typography.displayMedium.copy(fontSize = 38.sp, fontWeight = FontWeight.Bold), color = Color.White)
                    Text("min", style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = 0.85f), modifier = Modifier.padding(start = 6.dp, bottom = 4.dp))
                }
                Text("estudiados hoy", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
            }
        }
    }
}

@Composable
private fun TarjetaRacha(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    valor: String,
    etiqueta: String,
    modifier: Modifier = Modifier,
) {
    Cristal(modifier, forma = RoundedCornerShape(22.dp), oscuro = true) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2E2742)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icono, contentDescription = null, tint = Coral, modifier = Modifier.size(20.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(valor, style = MaterialTheme.typography.titleLarge, color = Blanco, fontWeight = FontWeight.Bold)
                Text(etiqueta, style = MaterialTheme.typography.labelSmall, color = TextoSecundario, maxLines = 1)
            }
        }
    }
}

@Composable
private fun ProgresoSemanal(estado: InicioEstado) {
    val objetivo = estado.objetivoSemana.coerceAtLeast(1)
    val progreso by animateFloatAsState((estado.minutosSemana.toFloat() / objetivo).coerceIn(0f, 1f), tween(850), label = "avance semanal")

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Esta semana", style = MaterialTheme.typography.titleSmall, color = Blanco)
            Text(
                "${ReglasEstadisticas.formatoDuracion(estado.minutosSemana)} / ${ReglasEstadisticas.formatoDuracion(estado.objetivoSemana)}",
                style = MaterialTheme.typography.labelMedium,
                color = TextoSecundario,
            )
        }
        Barritas(progreso, alto = 8.dp)
    }
}

@Composable
private fun TarjetaAsignaturaItem(
    nombre: String,
    icono: com.ucam.focus.domain.modelo.IconoAsignatura,
    minutosTotales: Int,
    minutosSemana: Int,
    onClick: () -> Unit,
) {
    Cristal(Modifier.fillMaxWidth(), forma = RoundedCornerShape(22.dp), oscuro = true, onClick = onClick) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF2F2942)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icono.vector(), contentDescription = null, tint = Coral, modifier = Modifier.size(24.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(nombre, style = MaterialTheme.typography.titleMedium, color = Blanco, maxLines = 1)
                Text(
                    if (minutosSemana > 0) "${ReglasEstadisticas.formatoDuracion(minutosSemana)} esta semana" else "${ReglasEstadisticas.formatoDuracion(minutosTotales)} acumuladas",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario,
                )
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = "Abrir asignatura", tint = TextoSecundario, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun EstadoVacio(onCrear: () -> Unit) {
    AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically(initialOffsetY = { it / 8 })) {
        Cristal(Modifier.fillMaxWidth(), forma = RoundedCornerShape(24.dp), oscuro = true, onClick = onCrear) {
            Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Empieza por una asignatura", style = MaterialTheme.typography.titleMedium, color = Blanco)
                Text("Crea tu primer espacio y registra tus sesiones de estudio.", color = TextoSecundario, style = MaterialTheme.typography.bodyMedium)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Crear asignatura", color = Coral, style = MaterialTheme.typography.labelLarge)
                    Icon(Icons.Rounded.ArrowForward, null, tint = Coral, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
