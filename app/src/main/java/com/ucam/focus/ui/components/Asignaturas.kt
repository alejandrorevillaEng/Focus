package com.ucam.focus.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ucam.focus.R
import com.ucam.focus.domain.modelo.IconoAsignatura
import com.ucam.focus.domain.reglas.Validaciones
import com.ucam.focus.ui.theme.BarraVacia
import com.ucam.focus.ui.theme.Blanco
import com.ucam.focus.ui.theme.Cifra
import com.ucam.focus.ui.theme.Coral
import com.ucam.focus.ui.theme.CoralSuave
import com.ucam.focus.ui.theme.Tinta

/** Iconografía vectorial Material: sencilla, consistente y sin ilustraciones 3D. */
@DrawableRes
fun IconoAsignatura.imagen(): Int = when (this) {
    IconoAsignatura.MOVIL -> R.drawable.icono_mobile
    IconoAsignatura.CUBO -> R.drawable.icono_cube
    IconoAsignatura.ESCUDO -> R.drawable.icono_shield
    IconoAsignatura.BOMBILLA -> R.drawable.icono_bulb
    IconoAsignatura.MATRAZ -> R.drawable.icono_lab
    IconoAsignatura.CARPETA -> R.drawable.icono_folder
    IconoAsignatura.LUPA -> R.drawable.icono_zoom
    IconoAsignatura.DIANA -> R.drawable.icono_target
}

fun IconoAsignatura.vector() = when (this) {
    IconoAsignatura.MOVIL -> Icons.Rounded.PhoneAndroid
    IconoAsignatura.CUBO -> Icons.Rounded.Category
    IconoAsignatura.ESCUDO -> Icons.Rounded.Security
    IconoAsignatura.BOMBILLA -> Icons.Rounded.Lightbulb
    IconoAsignatura.MATRAZ -> Icons.Rounded.Science
    IconoAsignatura.CARPETA -> Icons.Rounded.Folder
    IconoAsignatura.LUPA -> Icons.Rounded.Search
    IconoAsignatura.DIANA -> Icons.Rounded.TrackChanges
}

/** Horas con una coma decimal: 12,5 h. */
fun horas(minutos: Int): String {
    val h = minutos / 60.0
    return if (h % 1.0 == 0.0) "%.0f".format(h) else "%.1f".format(h).replace('.', ',')
}

/**
 * Tarjeta de asignatura con iconografía Material y progreso semanal.
 */
@Composable
fun TarjetaAsignatura(
    nombre: String,
    icono: IconoAsignatura,
    minutosTotales: Int,
    progresoSemana: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progresoAnimado by animateFloatAsState(
        targetValue = progresoSemana.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 850),
        label = "progreso de asignatura",
    )
    Cristal(modifier.fillMaxWidth().height(112.dp).animateContentSize(), onClick = onClick, forma = RoundedCornerShape(22.dp), oscuro = true) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(Color(0xFF302B3D)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icono.vector(), contentDescription = null, tint = CoralSuave, modifier = Modifier.size(23.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(nombre, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(horas(minutosTotales), style = Cifra)
                    Text("h acumuladas", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(BarraVacia)) {
                    Box(Modifier.fillMaxWidth(progresoAnimado).height(4.dp).clip(CircleShape).background(Coral))
                }
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = "Abrir $nombre", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
        }
    }
}

/** Selector de icono: fila de iconos 3D, el elegido con un aro blanco. */
@Composable
private fun SelectorIcono(elegido: IconoAsignatura, onElegir: (IconoAsignatura) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(IconoAsignatura.entries) { icono ->
            val activo = icono == elegido
            Box(
                Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(if (activo) Blanco.copy(alpha = 0.18f) else Blanco.copy(alpha = 0.05f))
                    .border(BorderStroke(if (activo) 2.dp else 1.dp, if (activo) Blanco else Blanco.copy(alpha = 0.2f)), CircleShape)
                    .clickable(role = Role.RadioButton) { onElegir(icono) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(icono.vector(), contentDescription = icono.name.lowercase(), tint = if (activo) Color(0xFFD0C2F0) else Blanco, modifier = Modifier.size(27.dp))
            }
        }
    }
}

/** Datos que devuelve el diálogo al guardar. */
data class DatosAsignatura(
    val nombre: String,
    val descripcion: String,
    val icono: IconoAsignatura,
    val objetivoSemanalMin: Int,
)

/**
 * AlertDialog (Tema 3.3) para crear o editar una asignatura.
 * @param inicial null para crear una nueva.
 */
@Composable
fun AsignaturaDialog(
    inicial: DatosAsignatura?,
    onGuardar: (DatosAsignatura) -> Unit,
    onCancelar: () -> Unit,
) {
    var nombre by rememberSaveable { mutableStateOf(inicial?.nombre ?: "") }
    var descripcion by rememberSaveable { mutableStateOf(inicial?.descripcion ?: "") }
    var horasObjetivo by rememberSaveable { mutableStateOf(((inicial?.objetivoSemanalMin ?: 240) / 60).toString()) }
    var icono by rememberSaveable { mutableStateOf(inicial?.icono ?: IconoAsignatura.CARPETA) }
    var intentado by rememberSaveable { mutableStateOf(false) }

    val errorNombre = Validaciones.nombreAsignatura(nombre)
    val errorHoras = Validaciones.objetivoHoras(horasObjetivo)

    AlertDialog(
        onDismissRequest = onCancelar,
        containerColor = Tinta.copy(alpha = 0.96f),
        shape = RoundedCornerShape(28.dp),
        title = { Text(if (inicial == null) "Nueva asignatura" else "Editar asignatura") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SelectorIcono(icono) { icono = it }
                CampoTexto(
                    valor = nombre,
                    onCambio = { nombre = it },
                    etiqueta = "Nombre",
                    error = if (intentado || nombre.isNotEmpty()) errorNombre else null,
                )
                CampoTexto(valor = descripcion, onCambio = { descripcion = it }, etiqueta = "Nota (opcional)")
                CampoTexto(
                    valor = horasObjetivo,
                    onCambio = { horasObjetivo = it.filter(Char::isDigit).take(2) },
                    etiqueta = "Horas a la semana",
                    teclado = KeyboardType.Number,
                    accion = ImeAction.Done,
                    error = errorHoras,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                intentado = true
                if (errorNombre == null && errorHoras == null) {
                    onGuardar(DatosAsignatura(nombre, descripcion, icono, horasObjetivo.toInt() * 60))
                }
            }) { Text("Guardar", color = Blanco) }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar", color = Blanco.copy(alpha = 0.75f)) } },
    )
}

/** Diálogo de confirmación para borrar (no se puede deshacer). */
@Composable
fun ConfirmarBorrado(titulo: String, texto: String, onBorrar: () -> Unit, onCancelar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancelar,
        containerColor = Tinta.copy(alpha = 0.96f),
        shape = RoundedCornerShape(28.dp),
        title = { Text(titulo) },
        text = { Text(texto) },
        confirmButton = { TextButton(onClick = onBorrar) { Text("Borrar", color = Coral) } },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar", color = Blanco) } },
    )
}

