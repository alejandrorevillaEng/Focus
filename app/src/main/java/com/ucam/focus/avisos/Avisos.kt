package com.ucam.focus.avisos

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ucam.focus.R
import com.ucam.focus.domain.modelo.Fase
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Avisos de la sesión (Tema 3.3): notificaciones, sonido con MediaPlayer y vibración.
 * El móvil está boca abajo, así que no basta con la pantalla: hay que sonar y vibrar.
 */
@Singleton
class Avisos @Inject constructor(@param:ApplicationContext private val context: Context) {

    private val notificaciones = NotificationManagerCompat.from(context)
    private var reproductor: MediaPlayer? = null

    /** El canal se crea una vez al arrancar la app (obligatorio desde Android 8). */
    fun crearCanal() {
        val canal = NotificationChannel(CANAL, "Sesión de estudio", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Avisa cuando acaba un pomodoro o un descanso y cuando levantas el móvil"
            // El sonido y la vibración los ponemos nosotros (MediaPlayer y Vibrator).
            setSound(null, null)
            enableVibration(false)
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    /** Ha terminado una fase: suena la campana, vibra y sale la notificación. */
    fun faseTerminada(nueva: Fase, minutosDescanso: Int, asignatura: String) {
        sonar()
        vibrar(longArrayOf(0, 300, 150, 300))
        val minutos = if (minutosDescanso == 1) "1 minuto" else "$minutosDescanso minutos"
        val (titulo, texto) = when (nueva) {
            Fase.ESTUDIO -> "Se acabó el descanso" to "Pon el móvil boca abajo para seguir con $asignatura."
            Fase.DESCANSO_CORTO -> "¡Pomodoro hecho!" to "Descansa $minutos. Puedes usar el móvil."
            Fase.DESCANSO_LARGO -> "¡Tanda completada!" to "Te toca un descanso largo de $minutos."
        }
        notificar(ID_FASE, titulo, texto)
    }

    /** Se ha levantado el móvil en mitad del estudio: vibración corta y aviso. */
    fun movilLevantado(asignatura: String) {
        vibrar(longArrayOf(0, 120))
        notificar(ID_LEVANTADO, "Sesión en pausa", "Has levantado el móvil. Déjalo boca abajo para seguir con $asignatura.")
    }

    /** Vuelve a estar boca abajo: el aviso de pausa ya no tiene sentido. */
    fun quitarAvisoLevantado() = notificaciones.cancel(ID_LEVANTADO)

    fun quitarTodo() {
        notificaciones.cancel(ID_FASE)
        notificaciones.cancel(ID_LEVANTADO)
        reproductor?.release()
        reproductor = null
    }

    private fun notificar(id: Int, titulo: String, texto: String) {
        // Desde Android 13 hace falta el permiso POST_NOTIFICATIONS; si lo deniega, no se avisa.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        // Al tocarla se vuelve a la app tal como estaba (no abre otra pantalla nueva).
        val abrir = context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
            PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }
        val notificacion = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(abrir)
            .setAutoCancel(true)
            .build()
        notificaciones.notify(id, notificacion)
    }

    /** Campana con MediaPlayer. Si el móvil está en silencio o en vibración, no suena. */
    private fun sonar() {
        val audio = context.getSystemService(AudioManager::class.java)
        if (audio.ringerMode != AudioManager.RINGER_MODE_NORMAL) return
        reproductor?.release()
        reproductor = MediaPlayer.create(context, R.raw.campana)?.apply {
            setOnCompletionListener {
                it.release()
                if (reproductor === it) reproductor = null
            }
            start()
        }
    }

    private fun vibrar(patron: LongArray) {
        val vibrador: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }
        if (vibrador.hasVibrator()) vibrador.vibrate(VibrationEffect.createWaveform(patron, -1))
    }

    private companion object {
        const val CANAL = "sesion"
        const val ID_FASE = 1
        const val ID_LEVANTADO = 2
    }
}
