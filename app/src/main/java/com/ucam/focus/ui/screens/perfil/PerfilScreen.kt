package com.ucam.focus.ui.screens.perfil

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.focus.domain.reglas.ReglasEstadisticas
import com.ucam.focus.ui.components.BarraInferior
import com.ucam.focus.ui.components.BotonBlanco
import com.ucam.focus.ui.components.ConfirmarBorrado
import com.ucam.focus.ui.components.Cristal
import com.ucam.focus.ui.components.FondoFoto
import com.ucam.focus.ui.components.GraficoLineaCurva
import com.ucam.focus.ui.components.Pestana
import com.ucam.focus.ui.components.horas
import com.ucam.focus.ui.components.rememberFondo
import com.ucam.focus.ui.theme.Blanco
import com.ucam.focus.ui.theme.Coral
import com.ucam.focus.ui.theme.LavandaClara
import com.ucam.focus.ui.theme.SuperficieSecundaria
import com.ucam.focus.ui.theme.TextoSecundario
import com.ucam.focus.ui.theme.Tinta

@Composable
fun PerfilScreen(
    usarRail: Boolean,
    onInicio: () -> Unit,
    onEstudiar: (Long) -> Unit,
    onCrearAsignatura: () -> Unit,
    onAbrirAjustes: () -> Unit = {},
    viewModel: PerfilViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var borrando by rememberSaveable { mutableStateOf(false) }
    var mostrandoPreferencias by rememberSaveable { mutableStateOf(false) }
    var mostrandoCuentaDialogo by rememberSaveable { mutableStateOf(false) }
    val margenes = WindowInsets.safeDrawing.asPaddingValues()

    FondoFoto(rememberFondo()) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val dosColumnas = maxWidth >= 760.dp
            val relleno = PaddingValues(
                start = if (usarRail) 100.dp else 20.dp,
                end = 20.dp,
                top = margenes.calculateTopPadding() + 16.dp,
                bottom = margenes.calculateBottomPadding() + if (usarRail) 30.dp else 145.dp,
            )
            AnimatedContent(
                targetState = estado.cargando,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(140)) },
                label = "carga perfil",
            ) { cargando ->
                if (cargando) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            CircularProgressIndicator(color = Coral, strokeWidth = 2.5.dp)
                            Text("Preparando tu progreso…", color = TextoSecundario, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                } else {
                    if (dosColumnas) {
                        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                            ColumnaScroll(Modifier.weight(1f), relleno.sinFinal()) {
                                CabeceraPerfil(estado.nombre, estado.email, onAbrirAjustes)
                                CuadriculaLogros(estado)
                                HeroActividad(estado)
                            }
                            ColumnaScroll(Modifier.weight(1f), relleno.sinInicio()) {
                                ListaOpcionesAcceso(onAbrirAjustes, { mostrandoPreferencias = true }, { mostrandoCuentaDialogo = true })
                                Cuenta(
                                    tieneDatosDemo = estado.tieneDatosDemo,
                                    onSimularDemo = viewModel::simularDatosDePrueba,
                                    onEliminarDemo = viewModel::eliminarDatosDePrueba,
                                    onCerrarSesion = viewModel::cerrarSesion,
                                    onBorrar = { borrando = true },
                                )
                            }
                        }
                    } else {
                        ColumnaScroll(Modifier.fillMaxSize().widthIn(max = 600.dp).align(Alignment.TopCenter), relleno) {
                            CabeceraPerfil(estado.nombre, estado.email, onAbrirAjustes)
                            CuadriculaLogros(estado)
                            HeroActividad(estado)
                            ListaOpcionesAcceso(onAbrirAjustes, { mostrandoPreferencias = true }, { mostrandoCuentaDialogo = true })
                            Cuenta(
                                tieneDatosDemo = estado.tieneDatosDemo,
                                onSimularDemo = viewModel::simularDatosDePrueba,
                                onEliminarDemo = viewModel::eliminarDatosDePrueba,
                                onCerrarSesion = viewModel::cerrarSesion,
                                onBorrar = { borrando = true },
                            )
                        }
                    }
                }
            }
        }
        BarraInferior(
            actual = Pestana.PERFIL,
            onInicio = onInicio,
            onEstudiar = { estado.ultimaAsignaturaId?.let(onEstudiar) ?: onCrearAsignatura() },
            onPerfil = {},
            vertical = usarRail,
            modifier = Modifier
                .align(if (usarRail) Alignment.CenterStart else Alignment.BottomCenter)
                .padding(margenes)
                .padding(14.dp),
        )
    }

    if (borrando) ConfirmarBorrado(
        titulo = "¿Borrar tu cuenta?",
        texto = "Se borrarán tus asignaturas y todas tus sesiones. No se puede deshacer.",
        onBorrar = { borrando = false; viewModel.borrarCuenta() },
        onCancelar = { borrando = false },
    )

    if (mostrandoPreferencias) {
        AlertDialog(
            onDismissRequest = { mostrandoPreferencias = false },
            containerColor = Tinta.copy(alpha = 0.96f),
            shape = RoundedCornerShape(28.dp),
            title = { Text("Preferencias", color = Blanco) },
            text = { Text("Las notificaciones, sonidos de campana y vibración al terminar los pomodoros están configurados para mantener tu concentración al máximo.", color = TextoSecundario) },
            confirmButton = {
                TextButton(onClick = { mostrandoPreferencias = false }) { Text("Entendido", color = Coral) }
            },
        )
    }

    if (mostrandoCuentaDialogo) {
        AlertDialog(
            onDismissRequest = { mostrandoCuentaDialogo = false },
            containerColor = Tinta.copy(alpha = 0.96f),
            shape = RoundedCornerShape(28.dp),
            title = { Text("Configuración de cuenta", color = Blanco) },
            text = { Text("Usuario actual: ${estado.nombre}\nCorreo: ${estado.email}\nTus datos de estudio se almacenan de forma segura localmente.", color = TextoSecundario) },
            confirmButton = {
                TextButton(onClick = { mostrandoCuentaDialogo = false }) { Text("Cerrar", color = Coral) }
            },
        )
    }
}

@Composable
private fun ColumnaScroll(modifier: Modifier, relleno: PaddingValues, contenido: @Composable () -> Unit) {
    Column(
        modifier
            .verticalScroll(rememberScrollState())
            .padding(relleno),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        contenido()
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun CabeceraPerfil(nombre: String, email: String, onAbrirAjustes: () -> Unit) {
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Mi perfil", style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold), color = Blanco)
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SuperficieSecundaria)
                    .clickable(onClick = onAbrirAjustes),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = "Ajustes", tint = Blanco, modifier = Modifier.size(20.dp))
            }
        }
        Box(
            Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(Color(0xFF332A4A)),
            contentAlignment = Alignment.Center,
        ) {
            Text(nombre.take(1).uppercase().ifEmpty { "A" }, style = MaterialTheme.typography.displayMedium, color = LavandaClara, fontWeight = FontWeight.Bold)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(nombre.ifBlank { "Usuario" }, style = MaterialTheme.typography.titleLarge, color = Blanco, fontWeight = FontWeight.Bold)
            Text(email.ifBlank { "usuario@ucam.edu" }, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
        }
    }
}

@Composable
private fun CuadriculaLogros(estado: PerfilEstado) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TarjetaLogro(Icons.Rounded.Whatshot, "${estado.racha}", if (estado.racha == 1) "día seguido" else "días seguidos", Modifier.weight(1f))
            TarjetaLogro(Icons.Rounded.EmojiEvents, "${estado.mejorRacha}", "días récord", Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TarjetaLogro(Icons.Rounded.AccessTime, horas(estado.minutosTotales), "horas estudiadas", Modifier.weight(1f))
            TarjetaLogro(Icons.Rounded.Timer, "${estado.pomodoros}", "pomodoros", Modifier.weight(1f))
        }
    }
}

@Composable
private fun TarjetaLogro(icono: ImageVector, valor: String, texto: String, modifier: Modifier) {
    Cristal(modifier, forma = RoundedCornerShape(22.dp), oscuro = true) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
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
                Text(texto, style = MaterialTheme.typography.labelSmall, color = TextoSecundario, maxLines = 1)
            }
        }
    }
}

@Composable
private fun HeroActividad(estado: PerfilEstado) {
    val total = estado.ultimos7Dias.sum()
    val objetivo = 240
    val progreso by animateFloatAsState((total.toFloat() / objetivo).coerceIn(0f, 1f), tween(900, easing = FastOutSlowInEasing), label = "progreso semanal")

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Tu progreso", style = MaterialTheme.typography.titleLarge, color = Blanco)
            Surface(shape = RoundedCornerShape(50), color = SuperficieSecundaria) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("Semanal", color = TextoSecundario, style = MaterialTheme.typography.labelMedium)
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = TextoSecundario, modifier = Modifier.size(16.dp))
                }
            }
        }
        Cristal(Modifier.fillMaxWidth(), forma = RoundedCornerShape(24.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GraficoLineaCurva(estado.ultimos7Dias, estado.hoy, Modifier.fillMaxWidth().height(150.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (total == 0) "Tu primera sesión empieza aquí." else "${ReglasEstadisticas.formatoDuracion(total)} estudiados esta semana",
                        color = TextoSecundario,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text("${(progreso * 100).toInt()}%", color = Coral, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun ListaOpcionesAcceso(
    onAbrirAjustes: () -> Unit,
    onAbrirPreferencias: () -> Unit,
    onAbrirCuenta: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TarjetaOpcion(
            icono = Icons.Rounded.Settings,
            titulo = "Ajustes de pomodoro",
            subtitulo = "Personaliza la duración de cada fase",
            onClick = onAbrirAjustes,
        )
        TarjetaOpcion(
            icono = Icons.Rounded.Tune,
            titulo = "Preferencias",
            subtitulo = "Notificaciones, sonidos y vibración",
            onClick = onAbrirPreferencias,
        )
        TarjetaOpcion(
            icono = Icons.Rounded.ManageAccounts,
            titulo = "Configuración de cuenta",
            subtitulo = "Gestión de perfil y credenciales",
            onClick = onAbrirCuenta,
        )
    }
}

@Composable
private fun TarjetaOpcion(
    icono: ImageVector,
    titulo: String,
    subtitulo: String,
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
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF2E2742)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icono, contentDescription = null, tint = Coral, modifier = Modifier.size(20.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium, color = Blanco)
                Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextoSecundario, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun Cuenta(
    tieneDatosDemo: Boolean,
    onSimularDemo: () -> Unit,
    onEliminarDemo: () -> Unit,
    onCerrarSesion: () -> Unit,
    onBorrar: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Cuenta", style = MaterialTheme.typography.titleLarge, color = Blanco)
        BotonBlanco("Cerrar sesión", Icons.AutoMirrored.Rounded.Logout, onClick = onCerrarSesion)
        if (tieneDatosDemo) {
            Text(
                "Eliminar datos demo",
                color = Color(0xFFE28B9B),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .padding(start = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onEliminarDemo)
                    .padding(8.dp),
            )
        } else {
            Text(
                "Simular datos de prueba (Demo)",
                color = LavandaClara,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .padding(start = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onSimularDemo)
                    .padding(8.dp),
            )
        }
        Text(
            "Borrar mi cuenta",
            color = Color(0xFFE28B9B),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .padding(start = 4.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onBorrar)
                .padding(8.dp),
        )
    }
}

private fun PaddingValues.sinFinal() = PaddingValues(start = calculateLeftPadding(LayoutDirection.Ltr), top = calculateTopPadding(), bottom = calculateBottomPadding())
private fun PaddingValues.sinInicio() = PaddingValues(end = calculateRightPadding(LayoutDirection.Ltr), top = calculateTopPadding(), bottom = calculateBottomPadding())
