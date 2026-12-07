package com.ucam.focus.domain.reglas

/** Reglas de los formularios. Devuelven el mensaje de error o null si el valor es válido. */
object Validaciones {
    private val REGEX_EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun nombreUsuario(valor: String): String? = when {
        valor.isBlank() -> "Escribe un nombre de usuario"
        valor.trim().length < 3 -> "Mínimo 3 caracteres"
        valor.trim().length > 20 -> "Máximo 20 caracteres"
        else -> null
    }

    fun email(valor: String): String? = when {
        valor.isBlank() -> "Escribe tu correo"
        !REGEX_EMAIL.matches(valor.trim()) -> "El correo no es válido"
        else -> null
    }

    fun contrasena(valor: String): String? = when {
        valor.length < 8 -> "Mínimo 8 caracteres"
        valor.none { it.isDigit() } || valor.none { it.isLetter() } -> "Usa letras y números"
        else -> null
    }

    fun repetirContrasena(contrasena: String, repetida: String): String? =
        if (contrasena != repetida) "Las contraseñas no coinciden" else null

    fun nombreAsignatura(valor: String): String? = when {
        valor.isBlank() -> "Ponle un nombre"
        valor.trim().length > 30 -> "Máximo 30 caracteres"
        else -> null
    }

    /** Objetivo semanal en horas: entre 1 y 40. */
    fun objetivoHoras(valor: String): String? {
        val horas = valor.trim().toIntOrNull()
        return when {
            horas == null -> "Escribe un número de horas"
            horas !in 1..40 -> "Entre 1 y 40 horas"
            else -> null
        }
    }
}
