package com.ucam.focus.ui.navigation

import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.ucam.focus.ui.screens.ajustes.AjustesPomodoroScreen
import com.ucam.focus.ui.screens.detalle.DetalleScreen
import com.ucam.focus.ui.screens.inicio.InicioScreen
import com.ucam.focus.ui.screens.login.LoginScreen
import com.ucam.focus.ui.screens.perfil.PerfilScreen
import com.ucam.focus.ui.screens.registro.RegistroScreen
import com.ucam.focus.ui.screens.sesion.SesionScreen

/**
 * Navegación de toda la app (Navigation 3).
 */
@Composable
fun NavigationWrapper(sesionIniciada: Boolean, windowSizeClass: WindowSizeClass) {
    val backStack = rememberNavBackStack(if (sesionIniciada) Inicio() else Login)
    val ancho = windowSizeClass.widthSizeClass
    val usarRail = ancho != WindowWidthSizeClass.Compact
    val columnas = when (ancho) {
        WindowWidthSizeClass.Compact -> 1
        WindowWidthSizeClass.Medium -> 2
        else -> 3
    }

    // Al entrar o registrarse se va a Inicio; al cerrar sesión, de vuelta al Login.
    LaunchedEffect(sesionIniciada) {
        val enAcceso = backStack.lastOrNull() == Login || backStack.lastOrNull() == Registro
        if (sesionIniciada && enAcceso) backStack.reemplazarPor(Inicio())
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
            entry<Inicio> { clave ->
                InicioScreen(
                    abrirDialogoInicial = clave.abrirDialogo,
                    columnas = columnas,
                    usarRail = usarRail,
                    onAbrirAsignatura = { id -> backStack.add(Detalle(asignaturaId = id)) },
                    onEstudiar = { id -> backStack.add(Sesion(asignaturaId = id)) },
                    onAbrirPerfil = { backStack.reemplazarPor(Inicio(), Perfil) },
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
            entry<Perfil> {
                PerfilScreen(
                    usarRail = usarRail,
                    onInicio = { backStack.reemplazarPor(Inicio()) },
                    onEstudiar = { id -> backStack.add(Sesion(asignaturaId = id)) },
                    onCrearAsignatura = { backStack.reemplazarPor(Inicio(abrirDialogo = true)) },
                    onAbrirAjustes = { backStack.add(AjustesPomodoroNav) },
                )
            }
            entry<AjustesPomodoroNav> {
                AjustesPomodoroScreen(onVolver = { backStack.removeLastOrNull() })
            }
        },
    )
}

/** Vacía la pila y deja solo los destinos indicados. */
private fun NavBackStack<NavKey>.reemplazarPor(vararg destinos: NavKey) {
    clear()
    addAll(destinos)
}
