package com.ucam.focus.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.ucam.focus.domain.reglas.ReglasSensor
import kotlin.math.min

/** true si el móvil tiene acelerómetro (algunos emuladores no lo tienen). */
@Composable
fun rememberHayAcelerometro(): Boolean {
    val context = LocalContext.current
    return remember {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null
    }
}

/**
 * Escucha el acelerómetro y el sensor de proximidad mientras la pantalla está abierta
 * (SensorManager + SensorEventListener dentro de un DisposableEffect, como en el Tema 3.3).
 * Llama a [onCambio] solo cuando el móvil pasa de boca arriba a boca abajo o al revés.
 */
@Composable
fun DetectorBocaAbajo(onCambio: (Boolean) -> Unit) {
    val context = LocalContext.current
    val alCambiar by rememberUpdatedState(onCambio)

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val proximidad = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)

        var z = 0f
        var cerca: Boolean? = null
        var bocaAbajo = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(evento: SensorEvent) {
                when (evento.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> z = evento.values[2]
                    // "Cerca" si marca menos que su máximo (muchos sensores solo dan 0 o el máximo).
                    Sensor.TYPE_PROXIMITY -> cerca = evento.values[0] < min(evento.sensor.maximumRange, 5f)
                }
                val ahora = ReglasSensor.bocaAbajo(z, cerca, bocaAbajo)
                if (ahora != bocaAbajo) {
                    bocaAbajo = ahora
                    alCambiar(ahora)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, precision: Int) = Unit
        }

        acelerometro?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        proximidad?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }

        onDispose { sensorManager.unregisterListener(listener) }
    }
}

/**
 * Mantiene la pantalla encendida mientras esté en pantalla. Así el sensor sigue leyendo
 * durante toda la sesión sin necesitar un servicio en segundo plano.
 */
@Composable
fun MantenerPantallaEncendida() {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
}
