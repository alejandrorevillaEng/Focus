package com.ucam.focus.domain.modelo

/** Modelos que usa la interfaz. Son independientes de Room. */

data class Usuario(val id: Long, val nombre: String, val email: String)

data class Asignatura(
    val id: Long,
    val nombre: String,
    val descripcion: String,
    val icono: IconoAsignatura,
    val objetivoSemanalMin: Int,
    val minutosTotales: Int = 0,
)

data class Sesion(
    val id: Long,
    val asignaturaId: Long,
    val inicio: Long,
    val fin: Long,
    val minutosEstudio: Int,
    val pomodoros: Int,
    val interrupciones: Int,
)

/** Iconos 3D disponibles para las asignaturas (se guardan por su nombre). */
enum class IconoAsignatura { MOVIL, CUBO, ESCUDO, BOMBILLA, MATRAZ, CARPETA, LUPA, DIANA }

enum class Fase { ESTUDIO, DESCANSO_CORTO, DESCANSO_LARGO }

/** Tiempos del pomodoro. Por defecto 25 / 5 / 15 y descanso largo cada 4. */
data class AjustesPomodoro(
    val minEstudio: Int = 25,
    val minDescansoCorto: Int = 5,
    val minDescansoLargo: Int = 15,
    val pomodorosHastaLargo: Int = 4,
) {
    fun duracionMs(fase: Fase): Long = 60_000L * when (fase) {
        Fase.ESTUDIO -> minEstudio
        Fase.DESCANSO_CORTO -> minDescansoCorto
        Fase.DESCANSO_LARGO -> minDescansoLargo
    }

    /** Lo que se puede elegir en el perfil: estudio 5–60, descanso corto 1–15, largo 5–30 minutos. */
    fun limitado(): AjustesPomodoro = copy(
        minEstudio = minEstudio.coerceIn(5, 60),
        minDescansoCorto = minDescansoCorto.coerceIn(1, 15),
        minDescansoLargo = minDescansoLargo.coerceIn(5, 30),
        pomodorosHastaLargo = pomodorosHastaLargo.coerceIn(2, 8),
    )
}

/** Estado del temporizador en un momento dado (ver ReglasPomodoro). */
data class EstadoPomodoro(
    val fase: Fase = Fase.ESTUDIO,
    val acumuladoMs: Long = 0L,
    val corriendoDesde: Long? = null,
    val pomodorosHechos: Int = 0,
    val interrupciones: Int = 0,
    val estudioTotalMs: Long = 0L,
) {
    val corriendo: Boolean get() = corriendoDesde != null
}
