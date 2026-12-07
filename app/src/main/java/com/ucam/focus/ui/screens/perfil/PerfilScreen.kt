package com.ucam.focus.ui.screens.perfil

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.focus.R
import com.ucam.focus.domain.modelo.AjustesPomodoro
import com.ucam.focus.domain.reglas.ReglasEstadisticas
import com.ucam.focus.ui.components.BarraInferior
import com.ucam.focus.ui.components.BotonBlanco
import com.ucam.focus.ui.components.BotonRedondo
import com.ucam.focus.ui.components.ConfirmarBorrado
import com.ucam.focus.ui.components.Cristal
import com.ucam.focus.ui.components.FondoFoto
import com.ucam.focus.ui.components.GraficoSemana
import com.ucam.focus.ui.components.Pestana
import com.ucam.focus.ui.components.horas
import com.ucam.focus.ui.components.rememberFondo
import com.ucam.focus.ui.theme.Blanco
import com.ucam.focus.ui.theme.Coral

/**
 * Perfil: gráfico de la semana (Canvas), racha, totales, tiempos del pomodoro y la cuenta.
 * En pantallas anchas se reparte en dos columnas (diseño adaptativo).
 */
@Composable
fun PerfilScreen(
    usarRail: Boolean,
    onInicio: () -> Unit,
    onEstudiar: (Long) -> Unit,
    viewModel: PerfilViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var borrando by rememberSaveable { mutableStateOf(false) }
    val margenes = WindowInsets.safeDrawing.asPaddingValues()

    FondoFoto(rememberFondo()) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val dosColumnas = maxWidth >= 720.dp
            val relleno = PaddingValues(
                start = if (usarRail) 96.dp else 18.dp,
                end = 18.dp,
                top = margenes.calculateTopPadding() + 12.dp,
                bottom = margenes.calculateBottomPadding() + if (usarRail) 18.dp else 96.dp,
            )
            val estadisticas: @Composable () -> Unit = {
                Cabecera(estado.nombre, estado.email)
                Semana(estado)
                Datos(estado)
            }
            val ajustes: @Composable () -> Unit = {
                Ajustes(estado.ajustes, onCambiar = viewModel::cambiarAjustes, onRestablecer = viewModel::restablecerAjustes)
                Cuenta(onCerrarSesion = viewModel::cerrarSesion, onBorrar = { borrando = true })
            }

            if (dosColumnas) {
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    Columna(Modifier.weight(1f), relleno.sinFinal()) { estadisticas() }
                    Columna(Modifier.weight(1f), relleno.sinInicio()) {
                        Spacer(Modifier.height(4.dp))
                        ajustes()
                    }
                }
            } else {
                Columna(Modifier.fillMaxSize().widthIn(max = 640.dp).align(Alignment.TopCenter), relleno) {
                    estadisticas()
                    ajustes()
                }
            }
        }

        BarraInferior(
            actual = Pestana.PERFIL,
            onInicio = onInicio,
            onEstudiar = { estado.ultimaAsignaturaId?.let(onEstudiar) ?: onInicio() },
            onPerfil = {},
            vertical = usarRail,
            modifier = Modifier
                .align(if (usarRail) Alignment.CenterStart else Alignment.BottomCenter)
                .padding(margenes)
                .padding(14.dp),
        )
    }

    if (borrando) {
        ConfirmarBorrado(
            titulo = "¿Borrar tu cuenta?",
            texto = "Se borrarán tus asignaturas y todas tus sesiones. No se puede deshacer.",
            onBorrar = { borrando = false; viewModel.borrarCuenta() },
            onCancelar = { borrando = false },
        )
    }
}

@Composable
private fun Columna(modifier: Modifier, relleno: PaddingValues, contenido: @Composable () -> Unit) {
    // El relleno va dentro del scroll: así el contenido pasa por debajo de la barra y no se corta.
    Column(modifier.verticalScroll(rememberScrollState()).padding(relleno), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        contenido()
    }
}

@Composable
private fun Cabecera(nombre: String, email: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Cristal(Modifier.size(64.dp), forma = CircleShape) {
            Text(
                nombre.take(1).uppercase().ifEmpty { "·" },
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        Column {
            Text(nombre, style = MaterialTheme.typography.headlineSmall)
            Text(email, style = MaterialTheme.typography.bodyMedium, color = Blanco.copy(alpha = 0.85f))
        }
    }
}

@Composable
private fun Semana(estado: PerfilEstado) {
    Cristal(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text("Últimos 7 días", style = MaterialTheme.typography.titleMedium)
                Text(
                    ReglasEstadisticas.formatoDuracion(estado.ultimos7Dias.sum()),
                    style = MaterialTheme.typography.labelLarge,
                    color = Blanco.copy(alpha = 0.9f),
                )
            }
            Spacer(Modifier.height(10.dp))
            GraficoSemana(estado.ultimos7Dias, estado.hoy, Modifier.fillMaxWidth().height(170.dp))
            Text(
                if (estado.ultimos7Dias.sum() == 0) "Esta semana aún no has estudiado. ¡A por el primer pomodoro!"
                else "La línea discontinua es tu media diaria.",
                style = MaterialTheme.typography.bodySmall,
                color = Blanco.copy(alpha = 0.75f),
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

@Composable
private fun Datos(estado: PerfilEstado) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Dato(R.drawable.icono_fire, "${estado.racha}", if (estado.racha == 1) "día seguido" else "días seguidos", Modifier.weight(1f))
            Dato(R.drawable.icono_trophy, "${estado.mejorRacha}", "de récord", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Dato(R.drawable.icono_clock, horas(estado.minutosTotales), "horas en total", Modifier.weight(1f))
            Dato(R.drawable.icono_target, "${estado.pomodoros}", "pomodoros", Modifier.weight(1f))
        }
    }
}

@Composable
private fun Dato(@DrawableRes icono: Int, valor: String, texto: String, modifier: Modifier) {
    Cristal(modifier.height(84.dp)) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 12.dp).clearAndSetSemantics { contentDescription = "$valor $texto" },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Image(painterResource(icono), contentDescription = null, modifier = Modifier.size(48.dp))
            Column {
                Text(valor, style = MaterialTheme.typography.headlineSmall)
                Text(texto, style = MaterialTheme.typography.bodySmall, color = Blanco.copy(alpha = 0.85f))
            }
        }
    }
}

/** Tiempos del pomodoro guardados en SharedPreferences. */
@Composable
private fun Ajustes(ajustes: AjustesPomodoro, onCambiar: (AjustesPomodoro) -> Unit, onRestablecer: () -> Unit) {
    Text("Pomodoro", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
    Cristal(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Paso("Estudio", ajustes.minEstudio, paso = 5) { onCambiar(ajustes.copy(minEstudio = it)) }
            Paso("Descanso corto", ajustes.minDescansoCorto, paso = 1) { onCambiar(ajustes.copy(minDescansoCorto = it)) }
            Paso("Descanso largo", ajustes.minDescansoLargo, paso = 5) { onCambiar(ajustes.copy(minDescansoLargo = it)) }
            Text(
                "Descanso largo cada ${ajustes.pomodorosHastaLargo} pomodoros.",
                style = MaterialTheme.typography.bodySmall,
                color = Blanco.copy(alpha = 0.8f),
                modifier = Modifier.padding(vertical = 6.dp),
            )
        }
    }
    if (ajustes != AjustesPomodoro()) {
        Cristal(forma = RoundedCornerShape(50), onClick = onRestablecer) {
            Text("Volver a 25 / 5 / 15", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp))
        }
    }
}

/** Fila con − valor + para cambiar unos minutos. */
@Composable
private fun Paso(nombre: String, minutos: Int, paso: Int, onCambio: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(nombre, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        BotonRedondo(Icons.Rounded.Remove, "Menos minutos de $nombre", onClick = { onCambio(minutos - paso) }, tamano = 38.dp)
        Text(
            "$minutos min",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.widthIn(min = 76.dp).padding(horizontal = 8.dp),
            textAlign = TextAlign.Center,
        )
        BotonRedondo(Icons.Rounded.Add, "Más minutos de $nombre", onClick = { onCambio(minutos + paso) }, tamano = 38.dp)
    }
}

@Composable
private fun Cuenta(onCerrarSesion: () -> Unit, onBorrar: () -> Unit) {
    Text("Cuenta", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
    BotonBlanco("Cerrar sesión", Icons.AutoMirrored.Rounded.Logout, onClick = onCerrarSesion)
    Cristal(forma = RoundedCornerShape(50), oscuro = true, onClick = onBorrar) {
        Text(
            "Borrar mi cuenta",
            style = MaterialTheme.typography.labelLarge,
            color = Coral,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
        )
    }
}

/** En dos columnas, el margen derecho solo lo lleva la de la derecha y el izquierdo la de la izquierda. */
private fun PaddingValues.sinFinal() = PaddingValues(
    start = calculateLeftPadding(LayoutDirection.Ltr),
    top = calculateTopPadding(),
    bottom = calculateBottomPadding(),
)

private fun PaddingValues.sinInicio() = PaddingValues(
    end = calculateRightPadding(LayoutDirection.Ltr),
    top = calculateTopPadding(),
    bottom = calculateBottomPadding(),
)
