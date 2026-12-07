package com.ucam.focus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.ucam.focus.ui.theme.Blanco
import com.ucam.focus.ui.theme.BordeCristal
import com.ucam.focus.ui.theme.Coral
import com.ucam.focus.ui.theme.Tinta

@Composable
private fun coloresCampo() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Blanco,
    unfocusedTextColor = Blanco,
    focusedContainerColor = Blanco.copy(alpha = 0.10f),
    unfocusedContainerColor = Blanco.copy(alpha = 0.06f),
    focusedBorderColor = Blanco,
    unfocusedBorderColor = BordeCristal,
    focusedLabelColor = Blanco,
    unfocusedLabelColor = Blanco.copy(alpha = 0.75f),
    cursorColor = Blanco,
    errorBorderColor = Coral,
    errorLabelColor = Coral,
    errorSupportingTextColor = Coral,
    errorTextColor = Blanco,
    errorContainerColor = Blanco.copy(alpha = 0.06f),
    focusedLeadingIconColor = Blanco,
    unfocusedLeadingIconColor = Blanco.copy(alpha = 0.75f),
    focusedTrailingIconColor = Blanco,
    unfocusedTrailingIconColor = Blanco.copy(alpha = 0.75f),
)

/** Campo de texto pensado para ir sobre cristal: borde blanco y texto blanco. */
@Composable
fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    error: String? = null,
    teclado: KeyboardType = KeyboardType.Text,
    accion: ImeAction = ImeAction.Next,
    onAccion: () -> Unit = {},
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        leadingIcon = icono?.let { { Icon(it, contentDescription = null) } },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = teclado, imeAction = accion),
        keyboardActions = KeyboardActions(onDone = { onAccion() }),
        shape = RoundedCornerShape(18.dp),
        colors = coloresCampo(),
        modifier = modifier.fillMaxWidth(),
    )
}

/** Campo de contraseña con el ojo para mostrarla u ocultarla. */
@Composable
fun CampoContrasena(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    error: String? = null,
    accion: ImeAction = ImeAction.Done,
    onAccion: () -> Unit = {},
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        leadingIcon = icono?.let { { Icon(it, contentDescription = null) } },
        trailingIcon = {
            // Fuera del orden de foco: así «Siguiente» en el teclado salta al siguiente campo, no al ojo.
            IconButton(onClick = { visible = !visible }, modifier = Modifier.focusProperties { canFocus = false }) {
                Icon(
                    if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = if (visible) "Ocultar contraseña" else "Mostrar contraseña",
                )
            }
        },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = accion),
        keyboardActions = KeyboardActions(onDone = { onAccion() }),
        shape = RoundedCornerShape(18.dp),
        colors = coloresCampo(),
        modifier = modifier.fillMaxWidth(),
    )
}

/** Botón blanco a todo lo ancho (Entrar, Crear cuenta). Muestra una rueda mientras carga. */
@Composable
fun BotonAncho(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cargando: Boolean = false,
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(50))
            .background(Blanco)
            .clickable(enabled = !cargando, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (cargando) {
            CircularProgressIndicator(color = Tinta, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
        } else {
            Text(texto, color = Tinta, style = MaterialTheme.typography.labelLarge)
        }
    }
}
