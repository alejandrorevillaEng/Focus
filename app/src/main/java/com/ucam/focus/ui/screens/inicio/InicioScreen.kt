package com.ucam.focus.ui.screens.inicio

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.focus.R
import com.ucam.focus.domain.reglas.ReglasEstadisticas
import com.ucam.focus.ui.components.AsignaturaDialog
import com.ucam.focus.ui.components.BarraInferior
import com.ucam.focus.ui.components.Barritas
import com.ucam.focus.ui.components.Pestana
import com.ucam.focus.ui.components.Cristal
import com.ucam.focus.ui.components.FondoFoto
import com.ucam.focus.ui.components.TarjetaAsignatura
import com.ucam.focus.ui.components.rememberFondo
import com.ucam.focus.ui.theme.Blanco
import java.time.LocalTime

/**
 * Inicio: saludo, minutos de hoy, racha y las asignaturas en una LazyVerticalGrid (Tema 3.3).
 * @param columnas 2 en el móvil, más en pantallas anchas (diseño adaptativo).
 * @param usarRail true en pantallas anchas: la barra va a la izquierda en vertical.
 */
@Composable
fun InicioScreen(
    columnas: Int,
    usarRail: Boolean,
    onAbrirAsignatura: (Long) -> Unit,
    onEstudiar: (Long) -> Unit,
    onAbrirPerfil: () -> Unit,
    viewModel: InicioViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var creando by rememberSaveable { mutableStateOf(false) }
    val margenes = WindowInsets.safeDrawing.asPaddingValues()

    FondoFoto(rememberFondo()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(columnas),
            contentPadding = PaddingValues(
                start = if (usarRail) 96.dp else 18.dp,
                end = 18.dp,
                top = margenes.calculateTopPadding() + 12.dp,
                bottom = margenes.calculateBottomPadding() + if (usarRail) 18.dp else 96.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(span = { GridItemSpan(columnas) }) {
                Cabecera(nombre = estado.nombre, onAbrirPerfil = onAbrirPerfil)
            }
            item(span = { GridItemSpan(columnas) }) {
                Resumen(estado)
            }
            item(span = { GridItemSpan(columnas) }) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Tus asignaturas", style = MaterialTheme.typography.titleLarge)
                    Cristal(forma = RoundedCornerShape(50), onClick = { creando = true }) {
                        Text("Añadir", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp))
                    }
                }
            }
            if (!estado.cargando && estado.asignaturas.isEmpty()) {
                item(span = { GridItemSpan(columnas) }) {
                    Cristal(Modifier.fillMaxWidth(), onClick = { creando = true }) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Aún no tienes asignaturas", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Añade la primera para empezar a contar tus horas.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Blanco.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }
            items(estado.asignaturas, key = { it.asignatura.id }) { item ->
                TarjetaAsignatura(
                    nombre = item.asignatura.nombre,
                    icono = item.asignatura.icono,
                    minutosTotales = item.asignatura.minutosTotales,
                    progresoSemana = item.progresoSemana,
                    onClick = { onAbrirAsignatura(item.asignatura.id) },
                )
            }
        }

        // Estudiar: con la última asignatura usada; si no hay ninguna, primero hay que crearla.
        val estudiar = { estado.ultimaAsignaturaId?.let(onEstudiar) ?: run { creando = true } }
        BarraInferior(
            actual = Pestana.INICIO,
            onInicio = {},
            onEstudiar = estudiar,
            onPerfil = onAbrirPerfil,
            vertical = usarRail,
            modifier = Modifier
                .align(if (usarRail) Alignment.CenterStart else Alignment.BottomCenter)
                .padding(margenes)
                .padding(14.dp),
        )
    }

    if (creando) {
        AsignaturaDialog(
            inicial = null,
            onGuardar = { viewModel.crearAsignatura(it); creando = false },
            onCancelar = { creando = false },
        )
    }
}

@Composable
private fun Cabecera(nombre: String, onAbrirPerfil: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("focus.", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold))
        Cristal(Modifier.size(42.dp), forma = CircleShape, onClick = onAbrirPerfil) {
            Text(
                nombre.take(1).uppercase().ifEmpty { "·" },
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

@Composable
private fun Resumen(estado: InicioEstado) {
    val saludo = when (LocalTime.now().hour) {
        in 6..13 -> "Buenos días"
        in 14..20 -> "Buenas tardes"
        else -> "Buenas noches"
    }
    Column(Modifier.padding(top = 26.dp)) {
        Text(
            if (estado.nombre.isEmpty()) saludo else "$saludo, ${estado.nombre}",
            style = MaterialTheme.typography.bodyLarge,
            color = Blanco.copy(alpha = 0.92f),
        )
        Row(verticalAlignment = Alignment.Bottom) {
            val h = estado.minutosHoy / 60
            val m = estado.minutosHoy % 60
            if (h > 0) {
                Text("$h h ", style = MaterialTheme.typography.displayMedium)
            }
            Text(
                "$m min",
                style = if (h > 0) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displayMedium,
                modifier = if (h > 0) Modifier.padding(bottom = 8.dp) else Modifier,
            )
        }
        Text("estudiados hoy", style = MaterialTheme.typography.bodyMedium, color = Blanco.copy(alpha = 0.9f))

        Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(R.drawable.icono_fire, if (estado.racha == 1) "1 día seguido" else "${estado.racha} días seguidos")
            Chip(R.drawable.icono_trophy, "Récord ${estado.mejorRacha}")
        }

        if (estado.objetivoSemana > 0) {
            Cristal(Modifier.fillMaxWidth().padding(top = 14.dp), forma = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Esta semana", style = MaterialTheme.typography.labelLarge)
                        Text(
                            "${ReglasEstadisticas.formatoDuracion(estado.minutosSemana)} de ${ReglasEstadisticas.formatoDuracion(estado.objetivoSemana)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Blanco.copy(alpha = 0.85f),
                        )
                    }
                    Spacer(Modifier.size(8.dp))
                    Barritas(estado.minutosSemana.toFloat() / estado.objetivoSemana)
                }
            }
        }
    }
}

@Composable
private fun Chip(icono: Int, texto: String) {
    Cristal(forma = RoundedCornerShape(50)) {
        Row(
            Modifier.padding(start = 6.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Image(painterResource(icono), contentDescription = null, modifier = Modifier.size(26.dp))
            Text(texto, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
