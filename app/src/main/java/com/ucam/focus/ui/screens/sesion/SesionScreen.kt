package com.ucam.focus.ui.screens.sesion

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.focus.domain.modelo.Fase
import com.ucam.focus.ui.components.BotonRedondo
import com.ucam.focus.ui.components.DetectorBocaAbajo
import com.ucam.focus.ui.components.MantenerPantallaEncendida
import com.ucam.focus.ui.components.rememberHayAcelerometro
import com.ucam.focus.ui.theme.Blanco
import com.ucam.focus.ui.theme.Coral
import com.ucam.focus.ui.theme.FondoOscuro
import com.ucam.focus.ui.theme.LavandaClara
import com.ucam.focus.ui.theme.SuperficieSecundaria
import com.ucam.focus.ui.theme.TextoSecundario
import com.ucam.focus.ui.theme.Tinta
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val FondoEnfoque = Color(0xFF111019)
private val FondoDescanso = Color(0xFF141322)
private val FondoPausa = Color(0xFF1A1526)
private val AcentoEnfoque = Color(0xFFB49AEF)
private val AcentoDescanso = Color(0xFF9279CE)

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
    var mostrandoOpcionesSesion by rememberSaveable { mutableStateOf(false) }
    var mostrandoHito by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current
    val necesitaPermiso = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    var conPermiso by remember {
        mutableStateOf(!necesitaPermiso || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
    }
    var permisoPedido by rememberSaveable { mutableStateOf(false) }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido -> conPermiso = concedido }
    LaunchedEffect(Unit) {
        if (necesitaPermiso && !conPermiso && !permisoPedido) {
            permisoPedido = true
            pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    MantenerPantallaEncendida()
    if (hayAcelerometro) DetectorBocaAbajo(onCambio = viewModel::cambiarBocaAbajo)
    BackHandler { viewModel.terminar(onSalir) }

    val colorFondoObjetivo = when (estado.momento) {
        Momento.DESCANSO -> FondoDescanso
        Momento.PAUSA -> FondoPausa
        else -> FondoEnfoque
    }
    val colorFondo by animateColorAsState(colorFondoObjetivo, label = "fondo de fase")
    val terminar = { viewModel.terminar(onSalir) }

    val alternarModo = {
        demoBocaAbajo = !demoBocaAbajo
        viewModel.cambiarBocaAbajo(demoBocaAbajo)
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(colorFondo)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        val apaisado = maxWidth > maxHeight && maxHeight < 500.dp
        val compacto = maxHeight < 700.dp
        val diametro = (maxWidth * if (compacto) 0.86f else 0.90f).coerceAtMost(if (compacto) 300.dp else 330.dp)

        if (apaisado) {
            Row(
                Modifier
                    .fillMaxSize()
                    .widthIn(max = 900.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Cabecera(estado, terminar, { mostrandoOpcionesSesion = true })
                    Reloj(estado, diametro.coerceAtMost(220.dp))
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.Bottom)) {
                    FilaControlesReproduccion(estado, alternarModo, terminar, { mostrandoHito = true })
                    Avisos(estado, conPermiso)
                    DeslizarParaTerminar(terminar)
                }
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compacto) 10.dp else 14.dp),
            ) {
                Cabecera(estado, terminar, { mostrandoOpcionesSesion = true }, Modifier.fillMaxWidth())
                PillFaseBadge(estado)
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Reloj(estado, diametro)
                }
                FilaControlesReproduccion(estado, alternarModo, terminar, { mostrandoHito = true })
                Avisos(estado, conPermiso)
                DeslizarParaTerminar(terminar)
            }
        }
    }

    if (mostrandoOpcionesSesion) {
        AlertDialog(
            onDismissRequest = { mostrandoOpcionesSesion = false },
            containerColor = Tinta.copy(alpha = 0.96f),
            shape = RoundedCornerShape(28.dp),
            title = { Text("Opciones de sesión", color = Blanco) },
            text = { Text("Mantén el móvil boca abajo sobre la mesa para concentración activa. Si necesitas pausar, levántalo. Puedes terminar o saltar fase cuando desees.", color = TextoSecundario) },
            confirmButton = {
                TextButton(onClick = { mostrandoOpcionesSesion = false }) { Text("Entendido", color = Coral) }
            },
        )
    }

    if (mostrandoHito) {
        AlertDialog(
            onDismissRequest = { mostrandoHito = false },
            containerColor = Tinta.copy(alpha = 0.96f),
            shape = RoundedCornerShape(28.dp),
            title = { Text("¡Hito registrado!", color = Blanco) },
            text = { Text("Has marcado un hito importante en esta sesión de estudio. ¡Sigue así!", color = TextoSecundario) },
            confirmButton = {
                TextButton(onClick = { mostrandoHito = false }) { Text("Genial", color = Coral) }
            },
        )
    }
}

@Composable
private fun Cabecera(estado: SesionEstado, onVolver: () -> Unit, onAbrirOpciones: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        BotonRedondo(Icons.AutoMirrored.Rounded.ArrowBack, "Terminar y volver", onClick = onVolver)
        Column(Modifier.weight(1f)) {
            Text(estado.nombreAsignatura, style = MaterialTheme.typography.titleLarge, color = Blanco, maxLines = 1)
            Text(
                "Pomodoro ${estado.pomodoroEnTanda} de ${estado.pomodorosHastaLargo}",
                style = MaterialTheme.typography.labelSmall,
                color = TextoSecundario,
            )
        }
        BotonRedondo(Icons.Rounded.Settings, "Opciones", onClick = onAbrirOpciones)
    }
}

@Composable
private fun PillFaseBadge(estado: SesionEstado) {
    val esDescanso = estado.momento == Momento.DESCANSO
    val icono = if (esDescanso) Icons.Rounded.Coffee else Icons.Rounded.CenterFocusStrong
    val texto = when {
        estado.momento == Momento.PAUSA -> "Pausa"
        estado.fase == Fase.DESCANSO_LARGO -> "Descanso largo"
        estado.fase == Fase.DESCANSO_CORTO -> "Descanso corto"
        else -> "Enfoque"
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = Color(0xFF2C2442),
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icono, contentDescription = null, tint = Coral, modifier = Modifier.size(16.dp))
            Text(texto, color = Blanco, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun Reloj(estado: SesionEstado, diametro: androidx.compose.ui.unit.Dp) {
    val esDescanso = estado.momento == Momento.DESCANSO
    val acentoObjetivo = when {
        estado.momento == Momento.PAUSA -> Coral
        esDescanso -> AcentoDescanso
        else -> AcentoEnfoque
    }
    val acento by animateColorAsState(acentoObjetivo, label = "color del progreso")
    val esperando = estado.momento == Momento.ESPERANDO
    val respiracion = rememberInfiniteTransition(label = "respiracion del reloj")
    val pulso by respiracion.animateFloat(
        initialValue = 0.18f, targetValue = 0.38f,
        animationSpec = infiniteRepeatable(tween(1450), repeatMode = RepeatMode.Reverse),
        label = "pulso del anillo",
    )
    val progresoObjetivo = estado.progresoTanda.coerceIn(0f, 1f).coerceAtLeast(if (esperando) 0.08f else 0.015f)
    val progreso by animateFloatAsState(progresoObjetivo, animationSpec = spring(stiffness = 180f), label = "progreso")

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(diametro), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().semantics { contentDescription = "Progreso de la tanda: ${(progreso * 100).toInt()}%" }) {
                val grosor = 14.dp.toPx()
                val margen = grosor / 2f
                val tamanoVal = Size(size.width - grosor, size.height - grosor)
                val offsetVal = Offset(margen, margen)

                drawArc(
                    acento.copy(alpha = if (esperando) pulso else 0.16f),
                    -90f, 360f, false,
                    style = Stroke(grosor, cap = StrokeCap.Round),
                    topLeft = offsetVal, size = tamanoVal,
                )
                drawArc(
                    acento,
                    -90f, 360f * progreso, false,
                    style = Stroke(grosor, cap = StrokeCap.Round),
                    topLeft = offsetVal, size = tamanoVal,
                )
                val angulo = Math.toRadians((-90.0 + 360.0 * progreso).toDouble())
                val radio = (size.minDimension - grosor) / 2f
                val centro = Offset(size.width / 2f, size.height / 2f)
                val extremo = Offset(
                    centro.x + (cos(angulo) * radio).toFloat(),
                    centro.y + (sin(angulo) * radio).toFloat(),
                )
                drawCircle(acento.copy(alpha = 0.25f), radius = grosor * 1.6f, center = extremo)
                drawCircle(Color.White, radius = grosor * 0.45f, center = extremo)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SuperficieSecundaria),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.School, contentDescription = null, tint = Coral, modifier = Modifier.size(20.dp))
                }
                AnimatedContent(
                    targetState = mmss(estado.restanteMs),
                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(100)) },
                    label = "cambio de segundos",
                ) { tiempo ->
                    Text(
                        tiempo,
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 60.sp, fontWeight = FontWeight.Bold, letterSpacing = (-2.5).sp),
                        color = Blanco,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
                Text(
                    textoSubtituloReloj(estado),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario,
                    textAlign = TextAlign.Center,
                )
            }
        }
        // Indicadores segmentados por ciclo
        Row(Modifier.padding(top = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(estado.pomodorosHastaLargo) { indice ->
                val completado = indice < estado.pomodoroEnTanda - 1 || (estado.momento == Momento.DESCANSO && indice == estado.pomodoroEnTanda - 1)
                val enCurso = indice == estado.pomodoroEnTanda - 1 && estado.momento != Momento.DESCANSO
                val fondoSeg = when {
                    completado -> acento
                    enCurso -> acento.copy(alpha = 0.6f)
                    else -> Color.White.copy(alpha = 0.12f)
                }
                Box(
                    Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(fondoSeg),
                )
            }
        }
    }
}

private fun textoSubtituloReloj(estado: SesionEstado): String = when (estado.momento) {
    Momento.ESTUDIANDO -> "Boca abajo · concentración activa"
    Momento.PAUSA -> "Móvil levantado (pausa)"
    Momento.DESCANSO -> "Descanso en curso"
    Momento.ESPERANDO -> "Móvil listo sobre la mesa"
}

/** Fila de 3 controles calcada de la pantalla 2 de la referencia. */
@Composable
private fun FilaControlesReproduccion(
    estado: SesionEstado,
    onAlternar: () -> Unit,
    onTerminar: () -> Unit,
    onMarcarHito: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Izquierda: Marcador/Bandera
        BotonRedondo(
            icono = Icons.Rounded.Flag,
            descripcion = "Marcador de hito",
            onClick = onMarcarHito,
            tamano = 48.dp,
            fondo = SuperficieSecundaria,
            tinte = TextoSecundario,
        )

        // Centro: Botón circular gigante Lavanda (Pausa/Reanudar)
        val estaCorriendo = estado.momento == Momento.ESTUDIANDO
        Box(
            Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Coral)
                .clickable(role = Role.Button, onClick = onAlternar),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (estaCorriendo) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (estaCorriendo) "Pausar" else "Reanudar",
                tint = FondoOscuro,
                modifier = Modifier.size(30.dp),
            )
        }

        // Derecha: Siguiente fase / Terminar
        BotonRedondo(
            icono = Icons.Rounded.SkipNext,
            descripcion = "Siguiente fase",
            onClick = onTerminar,
            tamano = 48.dp,
            fondo = SuperficieSecundaria,
            tinte = TextoSecundario,
        )
    }
}

@Composable
private fun Avisos(estado: SesionEstado, conPermiso: Boolean) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        AnimatedVisibility(estado.momento == Momento.PAUSA, enter = fadeIn() + slideInVertically { it / 4 }, exit = fadeOut() + slideOutVertically { it / 4 }) {
            Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = Coral.copy(alpha = 0.15f)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(Icons.Rounded.PhoneAndroid, null, tint = Coral, modifier = Modifier.size(26.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Has levantado el móvil", color = Blanco, style = MaterialTheme.typography.titleSmall)
                        Text("Déjalo boca abajo para reanudar el enfoque.", color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("${estado.interrupciones}", color = Coral, style = MaterialTheme.typography.headlineMedium)
                }
            }
        }
        AnimatedVisibility(estado.momento == Momento.ESPERANDO, enter = fadeIn(), exit = fadeOut()) {
            Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = SuperficieSecundaria) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(Icons.Rounded.ScreenRotation, null, tint = Coral, modifier = Modifier.size(24.dp))
                    Text(
                        "Deja el móvil boca abajo sobre la mesa para iniciar el temporizador.",
                        color = Blanco,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        if (!conPermiso && estado.momento == Momento.ESPERANDO) {
            Text("Sin permiso de notificaciones: la alarma sonará y vibrará al terminar cada fase.", Modifier.fillMaxWidth(), color = TextoSecundario, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun DeslizarParaTerminar(onTerminar: () -> Unit) {
    val scope = rememberCoroutineScope()
    val circulo = 46.dp
    val circuloPx = with(LocalDensity.current) { circulo.toPx() }
    var recorrido by remember { mutableFloatStateOf(0f) }
    var x by remember { mutableFloatStateOf(0f) }
    val avance = if (recorrido > 0f) x / recorrido else 0f

    Surface(
        Modifier
            .fillMaxWidth()
            .height(58.dp),
        shape = RoundedCornerShape(50),
        color = SuperficieSecundaria,
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(6.dp)
                .onSizeChanged { recorrido = (it.width - circuloPx).coerceAtLeast(0f) },
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                "Desliza para terminar la sesión",
                Modifier
                    .fillMaxWidth()
                    .padding(start = circulo)
                    .alpha(1f - avance),
                color = TextoSecundario,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
            )
            Box(
                Modifier
                    .offset { IntOffset(x.roundToInt(), 0) }
                    .size(circulo)
                    .clip(CircleShape)
                    .background(Coral)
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
            ) {
                Icon(Icons.Rounded.Stop, contentDescription = "Terminar sesión", tint = FondoOscuro)
            }
        }
    }
}

private fun mmss(ms: Long): String {
    val segundos = (ms + 999) / 1000
    return "%02d:%02d".format(segundos / 60, segundos % 60)
}
