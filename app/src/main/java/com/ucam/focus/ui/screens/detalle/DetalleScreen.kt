package com.ucam.focus.ui.screens.detalle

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.focus.domain.modelo.Sesion
import com.ucam.focus.domain.reglas.ReglasEstadisticas
import com.ucam.focus.ui.components.AsignaturaDialog
import com.ucam.focus.ui.components.BotonBlanco
import com.ucam.focus.ui.components.BotonRedondo
import com.ucam.focus.ui.components.ConfirmarBorrado
import com.ucam.focus.ui.components.Cristal
import com.ucam.focus.ui.components.DatosAsignatura
import com.ucam.focus.ui.components.FondoFoto
import com.ucam.focus.ui.components.GraficoSemana
import com.ucam.focus.ui.components.rememberFondo
import com.ucam.focus.ui.components.vector
import com.ucam.focus.ui.theme.Blanco
import com.ucam.focus.ui.theme.Coral
import com.ucam.focus.ui.theme.LavandaClara
import com.ucam.focus.ui.theme.SuperficieSecundaria
import com.ucam.focus.ui.theme.TextoSecundario
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class FiltroGrafico { SEMANA, MES, TODO }

@Composable
fun DetalleScreen(
    asignaturaId: Long,
    onVolver: () -> Unit,
    onEstudiar: (Long) -> Unit,
    viewModel: DetalleViewModel = hiltViewModel(),
) {
    LaunchedEffect(asignaturaId) { viewModel.cargar(asignaturaId) }
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var editando by rememberSaveable { mutableStateOf(false) }
    var borrando by rememberSaveable { mutableStateOf(false) }
    var filtro by rememberSaveable { mutableStateOf(FiltroGrafico.SEMANA) }
    val margenes = WindowInsets.safeDrawing.asPaddingValues()
    val asignatura = estado.asignatura

    FondoFoto(rememberFondo()) {
        LazyColumn(
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = margenes.calculateTopPadding() + 12.dp,
                bottom = margenes.calculateBottomPadding() + 140.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
        ) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BotonRedondo(Icons.AutoMirrored.Rounded.ArrowBack, "Volver", onClick = onVolver)
                    Spacer(Modifier.weight(1f))
                    BotonRedondo(Icons.Rounded.Edit, "Editar asignatura", onClick = { editando = true })
                    BotonRedondo(Icons.Rounded.Delete, "Borrar asignatura", onClick = { borrando = true })
                }
            }
            if (asignatura != null) {
                item {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(
                            Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color(0xFF332A4A)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(asignatura.icono.vector(), contentDescription = null, tint = LavandaClara, modifier = Modifier.size(34.dp))
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(asignatura.nombre, style = MaterialTheme.typography.headlineMedium, color = Blanco, fontWeight = FontWeight.Bold)
                            Text(
                                "${ReglasEstadisticas.formatoDuracion(estado.minutosSemana)} esta semana",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextoSecundario,
                            )
                        }
                    }
                }
                item {
                    FiltrosSegmentados(actual = filtro, onSeleccionar = { filtro = it })
                }
                item {
                    Cristal(Modifier.fillMaxWidth(), forma = RoundedCornerShape(24.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            GraficoSemana(
                                minutos = ReglasEstadisticas.minutosPorDia(estado.sesiones, java.time.LocalDate.now(), ZoneId.systemDefault()),
                                hoy = java.time.LocalDate.now(),
                                modifier = Modifier.fillMaxWidth().height(150.dp),
                            )
                        }
                    }
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MicroDato(Icons.Rounded.AccessTime, ReglasEstadisticas.formatoDuracion(estado.minutosSemana), "totales", Modifier.weight(1f))
                        MicroDato(Icons.Rounded.EmojiEvents, "${estado.pomodoros}", "pomodoros", Modifier.weight(1f))
                        MicroDato(Icons.Rounded.BarChart, "${estado.sesiones.size}", "sesiones", Modifier.weight(1f))
                    }
                }
                item {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Historial de sesiones", style = MaterialTheme.typography.titleLarge, color = Blanco, fontWeight = FontWeight.Bold)
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextoSecundario, modifier = Modifier.size(20.dp))
                    }
                }
                if (estado.sesiones.isEmpty()) {
                    item {
                        Cristal(Modifier.fillMaxWidth(), oscuro = true, forma = RoundedCornerShape(22.dp)) {
                            Row(
                                Modifier.padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Box(
                                    Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(SuperficieSecundaria),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = Coral, modifier = Modifier.size(22.dp))
                                }
                                Text("Aún no hay sesiones", style = MaterialTheme.typography.titleMedium, color = TextoSecundario)
                            }
                        }
                    }
                }
                items(estado.sesiones, key = { it.id }) { sesion -> FilaSesionItem(sesion) }
            }
        }

        BotonBlanco(
            texto = "Empezar a estudiar",
            icono = Icons.Rounded.PlayArrow,
            onClick = { onEstudiar(asignaturaId) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(margenes)
                .padding(16.dp),
        )
    }

    if (editando && asignatura != null) {
        AsignaturaDialog(
            inicial = DatosAsignatura(asignatura.nombre, asignatura.descripcion, asignatura.icono, asignatura.objetivoSemanalMin),
            onGuardar = { viewModel.editar(it); editando = false },
            onCancelar = { editando = false },
        )
    }
    if (borrando) {
        ConfirmarBorrado(
            titulo = "¿Borrar ${asignatura?.nombre ?: "la asignatura"}?",
            texto = "Se borrarán también todas sus sesiones. No se puede deshacer.",
            onBorrar = { borrando = false; viewModel.borrar(onVolver) },
            onCancelar = { borrando = false },
        )
    }
}

@Composable
private fun FiltrosSegmentados(actual: FiltroGrafico, onSeleccionar: (FiltroGrafico) -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = SuperficieSecundaria,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            FiltroItem("Semana", actual == FiltroGrafico.SEMANA, Modifier.weight(1f)) { onSeleccionar(FiltroGrafico.SEMANA) }
            FiltroItem("Mes", actual == FiltroGrafico.MES, Modifier.weight(1f)) { onSeleccionar(FiltroGrafico.MES) }
            FiltroItem("Todo", actual == FiltroGrafico.TODO, Modifier.weight(1f)) { onSeleccionar(FiltroGrafico.TODO) }
        }
    }
}

@Composable
private fun FiltroItem(texto: String, seleccionado: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(50))
            .background(if (seleccionado) Color(0xFF3B3056) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            texto,
            color = if (seleccionado) Blanco else TextoSecundario,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

@Composable
private fun MicroDato(icono: ImageVector, valor: String, etiqueta: String, modifier: Modifier) {
    Cristal(modifier, forma = RoundedCornerShape(20.dp), oscuro = true) {
        Column(
            Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icono, contentDescription = null, tint = Coral, modifier = Modifier.size(20.dp))
            Text(valor, style = MaterialTheme.typography.titleMedium, color = Blanco, fontWeight = FontWeight.Bold)
            Text(etiqueta, style = MaterialTheme.typography.labelSmall, color = TextoSecundario)
        }
    }
}

private val formatoDia = DateTimeFormatter.ofPattern("d", Locale.forLanguageTag("es"))
private val formatoMes = DateTimeFormatter.ofPattern("MMM", Locale.forLanguageTag("es"))
private val formatoHora = DateTimeFormatter.ofPattern("HH:mm", Locale.forLanguageTag("es"))

@Composable
private fun FilaSesionItem(sesion: Sesion) {
    val fecha = Instant.ofEpochMilli(sesion.inicio).atZone(ZoneId.systemDefault())
    Cristal(Modifier.fillMaxWidth(), oscuro = true, forma = RoundedCornerShape(20.dp)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Cristal(Modifier.size(48.dp), forma = RoundedCornerShape(14.dp)) {
                Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(fecha.format(formatoDia), style = MaterialTheme.typography.titleMedium, color = Blanco, fontWeight = FontWeight.Bold)
                    Text(fecha.format(formatoMes), style = MaterialTheme.typography.labelSmall, color = TextoSecundario)
                }
            }
            Column(Modifier.weight(1f)) {
                Text("Desde las ${fecha.format(formatoHora)}", style = MaterialTheme.typography.titleSmall, color = Blanco, fontWeight = FontWeight.Bold)
                val levantado = when (sesion.interrupciones) {
                    0 -> "sin levantarlo"
                    1 -> "lo levantaste 1 vez"
                    else -> "lo levantaste ${sesion.interrupciones} veces"
                }
                val pomodoros = if (sesion.pomodoros == 1) "1 pomodoro" else "${sesion.pomodoros} pomodoros"
                Text("$pomodoros, $levantado", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
            }
            Text(ReglasEstadisticas.formatoDuracion(sesion.minutosEstudio), style = MaterialTheme.typography.titleMedium, color = Coral, fontWeight = FontWeight.Bold)
        }
    }
}
