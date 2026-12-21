package com.ucam.focus.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Destinos de la app (Navigation 3). Cada uno es una clave serializable. */

@Serializable
data object Login : NavKey

@Serializable
data object Registro : NavKey

@Serializable
data class Inicio(val abrirDialogo: Boolean = false) : NavKey

/** Recibe un parámetro: el id de la asignatura que se va a mostrar. */
@Serializable
data class Detalle(val asignaturaId: Long) : NavKey

/** Pomodoro de una asignatura. También recibe su id. */
@Serializable
data class Sesion(val asignaturaId: Long) : NavKey

@Serializable
data object Perfil : NavKey

@Serializable
data object AjustesPomodoroNav : NavKey
