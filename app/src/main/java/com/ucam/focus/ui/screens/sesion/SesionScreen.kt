package com.ucam.focus.ui.screens.sesion

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animate
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.core.content.ContextCompat
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.focus.R
import com.ucam.focus.domain.modelo.Fase
import com.ucam.focus.ui.components.Barritas
import com.ucam.focus.ui.components.BotonRedondo
import com.ucam.focus.ui.components.Cristal
import com.ucam.focus.ui.components.DetectorBocaAbajo
import com.ucam.focus.ui.components.FondoFoto
import com.ucam.focus.ui.components.MantenerPantallaEncendida
import com.ucam.focus.ui.components.rememberFondo
import com.ucam.focus.ui.components.rememberHayAcelerometro
import com.ucam.focus.ui.theme.Blanco
import com.ucam.focus.ui.theme.Coral
import com.ucam.focus.ui.theme.Tinta
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Sesión de estudio: el pomodoro solo avanza con el móvil boca abajo.
 * - Sensores: acelerómetro + proximidad (DetectorBocaAbajo).
 * - Pantalla siempre encendida mientras dure la sesión.
 * - Si el móvil no tiene acelerómetro sale un botón para simularlo (modo demo).
 */
@Composable
fun SesionScreen(
    asignaturaId: Long,
    onSalir: () -> Unit,
    viewModel: SesionViewModel = hiltViewModel(),
) {
    LaunchedEffect(asignaturaId) { viewModel.cargar(asignaturaId) }
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val hayAcelerometro = rememberHayAcelerometro()
    var demoBocaAbajo by rememberSaveable { mutableStateOf(false) }

    // Permiso de notificaciones (Android 13+): se pide al empezar la primera sesión.
    // Si se deniega, la sesión funciona igual, pero solo con sonido y vibración.
    val context = LocalContext.current
    val necesitaPermiso = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    var conPermiso by remember {
        mutableStateOf(
            !necesitaPermiso || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var permisoPedido by rememberSaveable { mutableStateOf(false) }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        conPermiso = concedido
    }
    LaunchedEffect(Unit) {
        if (necesitaPermiso && !conPermiso && !permisoPedido) {
            permisoPedido = true
            pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    MantenerPantallaEncendida()
    if (hayAcelerometro) {
        DetectorBocaAbajo(onCambio = viewModel::cambiarBocaAbajo)
    }
    // Atrás también guarda lo estudiado antes de salir.
    BackHandler { viewModel.terminar(onSalir) }

    val fondo = when (estado.momento) {
        Momento.ESTUDIANDO -> R.drawable.sesion_boca_abajo
        Momento.ESPERANDO, Momento.PAUSA -> R.drawable.sesion_levantado
        Momento.DESCANSO -> rememberFondo()
    }

    FondoFoto(fondo, apagado = estado.momento == Momento.PAUSA) {
        BoxWithConstraints(
            Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            val apaisado = maxWidth > maxHeight && maxHeight < 480.dp
            val terminar = { viewModel.terminar(onSalir) }
            val demo: (() -> Unit)? = if (hayAcelerometro) null else {
                {
                    demoBocaAbajo = !demoBocaAbajo
                    viewModel.cambiarBocaAbajo(demoBocaAbajo)
                }
            }

            if (apaisado) {
                // Móvil girado: reloj a la izquierda y avisos a la derecha.
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Cabecera(estado, onVolver = terminar)
                        Reloj(estado)
                    }
                    Column(Modifier.weight(1f).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Bottom)) {
                        Avisos(estado, demo, demoBocaAbajo, conPermiso)
                        DeslizarParaTerminar(onTerminar = terminar)
                    }
                }
            } else {
                Column(
                    Modifier.fillMaxSize().widthIn(max = 520.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Cabecera(estado, onVolver = terminar)
                    Reloj(estado)
                    Spacer(Modifier.weight(1f))
                    Avisos(estado, demo, demoBocaAbajo, conPermiso)
                    DeslizarParaTerminar(onTerminar = terminar)
                }
            }
        }
    }
}

@Composable
private fun Cabecera(estado: SesionEstado, onVolver: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        BotonRedondo(Icons.AutoMirrored.Rounded.ArrowBack, "Terminar y volver", onClick = onVolver)
        Column {
            Text(estado.nombreAsignatura, style = MaterialTheme.typography.titleMedium)
            Text(subtitulo(estado), style = MaterialTheme.typography.bodyMedium, color = Blanco.copy(alpha = 0.85f))
        }
    }
}

private fun subtitulo(estado: SesionEstado): String = when (estado.momento) {
    Momento.PAUSA -> "En pausa"
    Momento.DESCANSO -> if (estado.fase == Fase.DESCANSO_LARGO) "Descanso largo" else "Descanso corto"
    else -> "Pomodoro ${estado.pomodoroEnTanda} de ${estado.pomodorosHastaLargo}"
}

/** Panel de cristal oscuro con la cuenta atrás, el estado y las barritas de la tanda. */
@Composable
private fun Reloj(estado: SesionEstado) {
    Cristal(Modifier.fillMaxWidth(), forma = RoundedCornerShape(30.dp), oscuro = true) {
        Column(
            Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(mmss(estado.restanteMs), style = MaterialTheme.typography.displayLarge)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 6.dp),
            ) {
                val color = if (estado.momento == Momento.PAUSA) Coral else Blanco
                Box(Modifier.size(16.dp).clip(CircleShape).background(color.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(color))
                }
                Text(textoEstado(estado), style = MaterialTheme.typography.labelLarge)
            }
            Barritas(estado.progresoTanda, Modifier.padding(start = 22.dp, end = 22.dp, top = 12.dp), total = 16, alto = 8.dp)
            Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                repeat(estado.pomodorosHastaLargo) { i ->
                    Text("${i + 1}", style = MaterialTheme.typography.labelSmall, color = Blanco.copy(alpha = 0.8f))
                }
            }
        }
    }
}

private fun textoEstado(estado: SesionEstado): String = when (estado.momento) {
    Momento.ESTUDIANDO -> "Boca abajo, el tiempo corre"
    Momento.PAUSA -> "Parado"
    Momento.DESCANSO -> "Descansa, puedes usar el móvil"
    Momento.ESPERANDO -> if (estado.pomodorosHechos == 0) "Pon el móvil boca abajo" else "Descanso terminado"
}

/** Aviso de pausa (en coral), ayuda para empezar, aviso de permiso y botón del modo demo. */
@Composable
private fun Avisos(estado: SesionEstado, demo: (() -> Unit)?, demoBocaAbajo: Boolean, conPermiso: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AnimatedVisibility(
            visible = estado.momento == Momento.PAUSA,
            enter = fadeIn() + slideInVertically { it / 3 },
            exit = fadeOut() + slideOutVertically { it / 3 },
        ) { AvisoPausa(estado) }

        if (estado.momento == Momento.ESPERANDO) {
            Cristal(Modifier.fillMaxWidth(), oscuro = true) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Blanco), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.ScreenRotation, contentDescription = null, tint = Tinta)
                    }
                    Text(
                        "Deja el móvil boca abajo sobre la mesa y el tiempo empezará a correr.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }

        if (!conPermiso && estado.momento == Momento.ESPERANDO) {
            Text(
                "Sin permiso de notificaciones: al acabar cada fase solo sonará y vibrará.",
                style = MaterialTheme.typography.bodySmall,
                color = Blanco.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (demo != null) {
            Cristal(Modifier.fillMaxWidth(), forma = RoundedCornerShape(50), onClick = demo) {
                Text(
                    if (demoBocaAbajo) "Modo demo: levantar el móvil" else "Modo demo: poner boca abajo",
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                )
            }
        }
    }
}

@Composable
private fun AvisoPausa(estado: SesionEstado) {
    Cristal(Modifier.fillMaxWidth(), forma = RoundedCornerShape(28.dp), oscuro = true) {
        Column(Modifier.padding(18.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Coral), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = Blanco)
                }
                Spacer(Modifier.weight(1f))
                Text(mmss(estado.restanteMs), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.alpha(0.7f))
            }
            Spacer(Modifier.height(12.dp))
            Text("Has levantado el móvil", style = MaterialTheme.typography.titleLarge)
            Text(
                "El tiempo está en pausa. Déjalo boca abajo para seguir.",
                style = MaterialTheme.typography.bodyMedium,
                color = Blanco.copy(alpha = 0.85f),
                modifier = Modifier.padding(top = 4.dp),
            )
            // Una rayita por cada vez que se ha levantado en esta sesión.
            val huecos = maxOf(3, estado.interrupciones).coerceAtMost(8)
            Row(
                Modifier.fillMaxWidth().padding(top = 12.dp).semantics {
                    contentDescription = "Levantado ${estado.interrupciones} veces"
                },
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                repeat(huecos) { i ->
                    Box(
                        Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(5.dp))
                            .background(if (i < estado.interrupciones) Coral else Color.White.copy(alpha = 0.25f)),
                    )
                }
            }
        }
    }
}

/** Píldora de cristal: se arrastra el círculo blanco hasta el final para terminar. */
@Composable
private fun DeslizarParaTerminar(onTerminar: () -> Unit) {
    val scope = rememberCoroutineScope()
    val circulo = 48.dp
    val circuloPx = with(LocalDensity.current) { circulo.toPx() }
    var recorrido by remember { mutableFloatStateOf(0f) }
    var x by remember { mutableFloatStateOf(0f) }
    val avance = if (recorrido > 0f) x / recorrido else 0f

    Cristal(Modifier.fillMaxWidth().height(60.dp), forma = RoundedCornerShape(50), oscuro = true) {
        Box(
            Modifier.fillMaxSize().padding(6.dp).onSizeChanged { recorrido = it.width - circuloPx },
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                "Desliza para terminar",
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(start = circulo).alpha(1f - avance),
            )
            Box(
                Modifier
                    .offset { IntOffset(x.roundToInt(), 0) }
                    .size(circulo)
                    .clip(CircleShape)
                    .background(Blanco)
                    .draggable(
                        orientation = Orientation.Horizontal,
                        state = rememberDraggableState { delta -> x = (x + delta).coerceIn(0f, recorrido) },
                        onDragStopped = {
                            if (x > recorrido * 0.85f) {
                                x = recorrido
                                onTerminar()
                            } else {
                                scope.launch { animate(x, 0f) { valor, _ -> x = valor } }
                            }
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Rounded.Stop, contentDescription = "Terminar sesión", tint = Tinta) }
        }
    }
}

private fun mmss(ms: Long): String {
    val segundos = (ms + 999) / 1000 // redondeo hacia arriba: 24:59,4 se ve 25:00
    return "%02d:%02d".format(segundos / 60, segundos % 60)
}
