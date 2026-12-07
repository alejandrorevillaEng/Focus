package com.ucam.focus.domain.reglas

/**
 * ¿Está el móvil boca abajo?
 *
 * - Acelerómetro: con la pantalla hacia arriba el eje Z marca unos +9,8 m/s² (la gravedad);
 *   boca abajo marca unos −9,8. Decimos que está boca abajo por debajo de −8.
 * - Para que no parpadee al moverlo un poco, una vez boca abajo hace falta subir de −6 para
 *   darlo por levantado (dos umbrales = histéresis).
 * - Proximidad: si el móvil tiene ese sensor, además tiene que haber algo tapando la pantalla
 *   (la mesa). Si no lo tiene o aún no ha dado lectura, se usa solo el acelerómetro.
 */
object ReglasSensor {
    const val UMBRAL_BOCA_ABAJO = -8f
    const val UMBRAL_LEVANTADO = -6f

    fun bocaAbajo(z: Float, cerca: Boolean?, estabaBocaAbajo: Boolean): Boolean {
        val porAcelerometro = if (estabaBocaAbajo) z < UMBRAL_LEVANTADO else z < UMBRAL_BOCA_ABAJO
        return porAcelerometro && cerca != false
    }
}
