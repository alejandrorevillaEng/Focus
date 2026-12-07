package com.ucam.focus.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.ucam.focus.R
import com.ucam.focus.ui.components.Barritas
import com.ucam.focus.ui.components.BotonBlanco
import com.ucam.focus.ui.components.Cristal
import com.ucam.focus.ui.components.FondoFoto

/**
 * Navegación de toda la app (Navigation 3, Tema 3.2).
 * La pila (backStack) es nuestra: navegar = backStack.add(destino), volver = removeLastOrNull().
 */
@Composable
fun NavigationWrapper(windowSizeClass: WindowSizeClass) {
    val backStack = rememberNavBackStack(Login)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<Login> { Provisional("Login") }
            entry<Registro> { Provisional("Registro") }
            entry<Inicio> { Provisional("Inicio") }
            entry<Detalle> { clave -> Provisional("Detalle ${clave.asignaturaId}") }
            entry<Sesion> { clave -> Provisional("Sesión ${clave.asignaturaId}") }
            entry<Perfil> { Provisional("Perfil") }
        },
    )
}

/** Pantalla de relleno que ya usa el tema (foto, cristal, botón blanco) hasta tener las de verdad. */
@Composable
private fun Provisional(nombre: String) {
    FondoFoto(R.drawable.fondo_atardecer_1) {
        Column(
            Modifier.safeDrawingPadding().padding(20.dp).align(Alignment.BottomCenter),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("focus.", style = MaterialTheme.typography.headlineMedium)
            Cristal(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(nombre, style = MaterialTheme.typography.titleLarge)
                    Text("Pantalla en construcción", style = MaterialTheme.typography.bodyMedium)
                    Barritas(progreso = 0.45f)
                }
            }
            Cristal(Modifier.fillMaxWidth(), oscuro = true) {
                Text("Cristal oscuro", Modifier.padding(16.dp))
            }
            BotonBlanco("Estudiar", Icons.Rounded.PlayArrow, onClick = {})
        }
    }
}
