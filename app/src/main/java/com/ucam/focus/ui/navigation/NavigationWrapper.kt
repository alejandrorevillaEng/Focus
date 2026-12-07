package com.ucam.focus.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.ucam.focus.ui.components.Cristal
import com.ucam.focus.ui.components.FondoFoto
import com.ucam.focus.ui.components.rememberFondo
import com.ucam.focus.ui.screens.detalle.DetalleScreen
import com.ucam.focus.ui.screens.inicio.InicioScreen
import com.ucam.focus.ui.screens.login.LoginScreen
import com.ucam.focus.ui.screens.registro.RegistroScreen
import com.ucam.focus.ui.screens.sesion.SesionScreen

/**
 * Navegación de toda la app (Navigation 3, Tema 3.2).
 * - La pila (backStack) es nuestra: navegar = backStack.add(destino), volver = removeLastOrNull().
 * - Las pantallas no conocen la navegación: reciben lambdas.
 * - Detalle y Sesion reciben un parámetro: el id de la asignatura.
 */
@Composable
fun NavigationWrapper(sesionIniciada: Boolean, windowSizeClass: WindowSizeClass) {
    val backStack = rememberNavBackStack(if (sesionIniciada) Inicio else Login)
    val ancho = windowSizeClass.widthSizeClass
    val usarRail = ancho != WindowWidthSizeClass.Compact
    val columnas = when (ancho) {
        WindowWidthSizeClass.Compact -> 2
        WindowWidthSizeClass.Medium -> 3
        else -> 4
    }

    // Al entrar o registrarse se va a Inicio; al cerrar sesión, de vuelta al Login.
    LaunchedEffect(sesionIniciada) {
        val enAcceso = backStack.lastOrNull() == Login || backStack.lastOrNull() == Registro
        if (sesionIniciada && enAcceso) backStack.reemplazarPor(Inicio)
        if (!sesionIniciada && !enAcceso) backStack.reemplazarPor(Login)
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<Login> { LoginScreen(onIrARegistro = { backStack.add(Registro) }) }
            entry<Registro> { RegistroScreen(onVolver = { backStack.removeLastOrNull() }) }
            entry<Inicio> {
                InicioScreen(
                    columnas = columnas,
                    usarRail = usarRail,
                    onAbrirAsignatura = { id -> backStack.add(Detalle(asignaturaId = id)) },
                    onEstudiar = { id -> backStack.add(Sesion(asignaturaId = id)) },
                    onAbrirPerfil = { backStack.reemplazarPor(Inicio, Perfil) },
                )
            }
            entry<Detalle> { clave ->
                DetalleScreen(
                    asignaturaId = clave.asignaturaId,
                    onVolver = { backStack.removeLastOrNull() },
                    onEstudiar = { id -> backStack.add(Sesion(asignaturaId = id)) },
                )
            }
            entry<Sesion> { clave ->
                SesionScreen(asignaturaId = clave.asignaturaId, onSalir = { backStack.removeLastOrNull() })
            }
            entry<Perfil> { Provisional("Perfil") }
        },
    )
}

/** Vacía la pila y deja solo los destinos indicados. */
private fun NavBackStack<NavKey>.reemplazarPor(vararg destinos: NavKey) {
    clear()
    addAll(destinos)
}

/** Pantalla de relleno hasta tener las de verdad (fases 6 a 8). */
@Composable
private fun Provisional(nombre: String) {
    FondoFoto(rememberFondo()) {
        Column(
            Modifier.safeDrawingPadding().padding(20.dp).align(Alignment.BottomCenter),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Cristal(Modifier.fillMaxWidth()) {
                Text(nombre, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(16.dp))
            }
        }
    }
}
