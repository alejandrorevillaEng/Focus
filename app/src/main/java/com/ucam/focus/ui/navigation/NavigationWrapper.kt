package com.ucam.focus.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay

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

/** Pantalla de relleno mientras se construyen las de verdad (fases 4 a 8). */
@Composable
private fun Provisional(nombre: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(nombre) }
}
