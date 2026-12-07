package com.ucam.focus.ui.screens.detalle

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.focus.domain.modelo.Sesion
import com.ucam.focus.domain.reglas.ReglasEstadisticas
import com.ucam.focus.ui.components.AsignaturaDialog
import com.ucam.focus.ui.components.Barritas
import com.ucam.focus.ui.components.BotonBlanco
import com.ucam.focus.ui.components.BotonRedondo
import com.ucam.focus.ui.components.ConfirmarBorrado
import com.ucam.focus.ui.components.Cristal
import com.ucam.focus.ui.components.DatosAsignatura
import com.ucam.focus.ui.components.FondoFoto
import com.ucam.focus.ui.components.IconoCirculo
import com.ucam.focus.ui.components.imagen
import com.ucam.focus.ui.components.rememberFondo
import com.ucam.focus.ui.theme.Blanco
import com.ucam.focus.ui.theme.Cifra
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Detalle de una asignatura: sus números y la lista de sesiones en una LazyColumn (Tema 3.3). */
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
    val margenes = WindowInsets.safeDrawing.asPaddingValues()
    val asignatura = estado.asignatura

    FondoFoto(rememberFondo()) {
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = margenes.calculateTopPadding() + 10.dp,
                bottom = margenes.calculateBottomPadding() + 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize().widthIn(max = 640.dp).align(Alignment.TopCenter),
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
                    Image(
                        painterResource(asignatura.icono.imagen()),
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).size(170.dp).rotate(-8f),
                    )
                }
                item {
                    Column {
                        Text(asignatura.nombre, style = MaterialTheme.typography.headlineMedium)
                        if (asignatura.descripcion.isNotBlank()) {
                            Text(asignatura.descripcion, style = MaterialTheme.typography.bodyMedium, color = Blanco.copy(alpha = 0.9f))
                        }
                    }
                }
                item {
                    Cristal(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            Text("Esta semana", style = MaterialTheme.typography.labelMedium, color = Blanco.copy(alpha = 0.85f))
                            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(ReglasEstadisticas.formatoDuracion(estado.minutosSemana), style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    "de ${ReglasEstadisticas.formatoDuracion(asignatura.objetivoSemanalMin)} que te pusiste",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Blanco.copy(alpha = 0.85f),
                                    modifier = Modifier.padding(bottom = 4.dp),
                                )
                            }
                            Spacer(Modifier.size(8.dp))
                            Barritas(estado.minutosSemana.toFloat() / asignatura.objetivoSemanalMin.coerceAtLeast(1), alto = 18.dp)
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Dato("Pomodoros", "${estado.pomodoros}", "en total", Icons.Rounded.Timer, Modifier.weight(1f))
                        Dato("Levantado", "${estado.interrupciones}", "veces", Icons.Rounded.PhoneAndroid, Modifier.weight(1f))
                    }
                }
                item {
                    Text("Sesiones", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
                }
                if (estado.sesiones.isEmpty()) {
                    item {
                        Cristal(Modifier.fillMaxWidth(), oscuro = true) {
                            Text(
                                "Todavía no has estudiado esta asignatura. Pulsa «Empezar a estudiar» y pon el móvil boca abajo.",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                }
                items(estado.sesiones, key = { it.id }) { sesion -> FilaSesion(sesion) }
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
private fun Dato(titulo: String, valor: String, unidad: String, icono: ImageVector, modifier: Modifier) {
    Cristal(modifier) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(titulo, style = MaterialTheme.typography.bodySmall)
                IconoCirculo(icono, tamano = 32.dp)
            }
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(valor, style = Cifra)
                Text(unidad, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(bottom = 4.dp))
            }
        }
    }
}

private val formatoDia = DateTimeFormatter.ofPattern("d", Locale.forLanguageTag("es"))
private val formatoMes = DateTimeFormatter.ofPattern("MMM", Locale.forLanguageTag("es"))
private val formatoHora = DateTimeFormatter.ofPattern("HH:mm", Locale.forLanguageTag("es"))

@Composable
private fun FilaSesion(sesion: Sesion) {
    val fecha = Instant.ofEpochMilli(sesion.inicio).atZone(ZoneId.systemDefault())
    Cristal(Modifier.fillMaxWidth(), oscuro = true, forma = RoundedCornerShape(20.dp)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Cristal(Modifier.size(48.dp), forma = RoundedCornerShape(14.dp)) {
                Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(fecha.format(formatoDia), style = MaterialTheme.typography.titleMedium)
                    Text(fecha.format(formatoMes), style = MaterialTheme.typography.labelSmall)
                }
            }
            Column(Modifier.weight(1f)) {
                Text("Desde las ${fecha.format(formatoHora)}", style = MaterialTheme.typography.titleSmall)
                val levantado = when (sesion.interrupciones) {
                    0 -> "sin levantarlo"
                    1 -> "lo levantaste 1 vez"
                    else -> "lo levantaste ${sesion.interrupciones} veces"
                }
                val pomodoros = if (sesion.pomodoros == 1) "1 pomodoro" else "${sesion.pomodoros} pomodoros"
                Text("$pomodoros, $levantado", style = MaterialTheme.typography.bodySmall, color = Blanco.copy(alpha = 0.8f))
            }
            Text(ReglasEstadisticas.formatoDuracion(sesion.minutosEstudio), style = MaterialTheme.typography.titleSmall)
        }
    }
}

