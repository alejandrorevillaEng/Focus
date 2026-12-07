package com.ucam.focus.ui.screens.registro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.focus.domain.reglas.Validaciones
import com.ucam.focus.ui.components.BotonAncho
import com.ucam.focus.ui.components.BotonRedondo
import com.ucam.focus.ui.components.CampoContrasena
import com.ucam.focus.ui.components.CampoTexto
import com.ucam.focus.ui.components.Cristal
import com.ucam.focus.ui.components.FondoFoto
import com.ucam.focus.ui.components.rememberFondo
import com.ucam.focus.ui.theme.Coral

@Composable
fun RegistroScreen(
    onVolver: () -> Unit,
    viewModel: RegistroViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var nombre by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var contrasena by rememberSaveable { mutableStateOf("") }
    var repetida by rememberSaveable { mutableStateOf("") }

    // Validación en vivo: el error de cada campo sale en cuanto se empieza a escribir en él.
    fun siEscrito(valor: String, error: String?) = if (valor.isEmpty()) null else error

    val crear = { viewModel.crearCuenta(nombre, email, contrasena, repetida) }

    FondoFoto(rememberFondo()) {
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .widthIn(max = 480.dp)
                .align(Alignment.Center),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BotonRedondo(Icons.AutoMirrored.Rounded.ArrowBack, "Volver", onClick = onVolver)
                Text("Crear cuenta", style = MaterialTheme.typography.headlineMedium)
            }
            Spacer(Modifier.weight(1f))
            Cristal(Modifier.fillMaxWidth().padding(top = 20.dp), oscuro = true) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    CampoTexto(
                        valor = nombre,
                        onCambio = { nombre = it; viewModel.limpiarError() },
                        etiqueta = "Nombre de usuario",
                        icono = Icons.Rounded.Person,
                        error = siEscrito(nombre, Validaciones.nombreUsuario(nombre)),
                    )
                    CampoTexto(
                        valor = email,
                        onCambio = { email = it; viewModel.limpiarError() },
                        etiqueta = "Correo",
                        icono = Icons.Rounded.Email,
                        teclado = KeyboardType.Email,
                        error = siEscrito(email, Validaciones.email(email)),
                    )
                    CampoContrasena(
                        valor = contrasena,
                        onCambio = { contrasena = it; viewModel.limpiarError() },
                        etiqueta = "Contraseña",
                        icono = Icons.Rounded.Lock,
                        accion = ImeAction.Next,
                        error = siEscrito(contrasena, Validaciones.contrasena(contrasena)),
                    )
                    CampoContrasena(
                        valor = repetida,
                        onCambio = { repetida = it; viewModel.limpiarError() },
                        etiqueta = "Repite la contraseña",
                        icono = Icons.Rounded.Lock,
                        onAccion = crear,
                        error = siEscrito(repetida, Validaciones.repetirContrasena(contrasena, repetida)),
                    )
                    estado.error?.let { Text(it, color = Coral, style = MaterialTheme.typography.bodyMedium) }
                    BotonAncho(
                        texto = "Crear cuenta",
                        onClick = crear,
                        cargando = estado.cargando,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
    }
}
