package com.ucam.focus.ui.screens.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.focus.ui.components.BotonAncho
import com.ucam.focus.ui.components.CampoContrasena
import com.ucam.focus.ui.components.CampoTexto
import com.ucam.focus.ui.components.Cristal
import com.ucam.focus.ui.components.FondoFoto
import com.ucam.focus.ui.components.rememberFondo
import com.ucam.focus.ui.theme.Blanco
import com.ucam.focus.ui.theme.Coral

@Composable
fun LoginScreen(
    onIrARegistro: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    // Estado del formulario con rememberSaveable: sobrevive a girar la pantalla (Tema 3.1)
    var usuario by rememberSaveable { mutableStateOf("") }
    var contrasena by rememberSaveable { mutableStateOf("") }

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
            verticalArrangement = Arrangement.Bottom,
        ) {
            Spacer(Modifier.weight(1f))
            Text("focus.", style = MaterialTheme.typography.displayMedium)
            Text(
                "Estudia con el móvil boca abajo. Si lo levantas, el tiempo se para.",
                style = MaterialTheme.typography.bodyLarge,
                color = Blanco.copy(alpha = 0.9f),
                modifier = Modifier.padding(top = 4.dp, bottom = 22.dp),
            )
            Cristal(Modifier.fillMaxWidth(), oscuro = true) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Entrar", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 6.dp))
                    CampoTexto(
                        valor = usuario,
                        onCambio = { usuario = it; viewModel.limpiarError() },
                        etiqueta = "Usuario o correo",
                        icono = Icons.Rounded.Person,
                    )
                    CampoContrasena(
                        valor = contrasena,
                        onCambio = { contrasena = it; viewModel.limpiarError() },
                        etiqueta = "Contraseña",
                        icono = Icons.Rounded.Lock,
                        accion = ImeAction.Done,
                        onAccion = { viewModel.entrar(usuario, contrasena) },
                    )
                    estado.error?.let {
                        Text(it, color = Coral, style = MaterialTheme.typography.bodyMedium)
                    }
                    BotonAncho(
                        texto = "Entrar",
                        onClick = { viewModel.entrar(usuario, contrasena) },
                        cargando = estado.cargando,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
            TextButton(onClick = onIrARegistro, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp)) {
                Text("¿No tienes cuenta? Crear una", color = Blanco)
            }
        }
    }
}
