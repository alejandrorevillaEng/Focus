package com.ucam.focus.domain.reglas

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Las contraseñas nunca se guardan en claro: se guarda un hash PBKDF2 con una sal aleatoria por usuario.
 */
object HashContrasena {
    private const val ITERACIONES = 120_000
    private const val LONGITUD_BITS = 256

    fun generarSal(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    fun hash(contrasena: String, sal: String): String {
        val spec = PBEKeySpec(contrasena.toCharArray(), Base64.getDecoder().decode(sal), ITERACIONES, LONGITUD_BITS)
        val clave = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        spec.clearPassword()
        return Base64.getEncoder().encodeToString(clave)
    }

    /** Compara en tiempo constante para no dar pistas por el tiempo de respuesta. */
    fun verificar(contrasena: String, sal: String, hashGuardado: String): Boolean =
        MessageDigest.isEqual(hash(contrasena, sal).toByteArray(), hashGuardado.toByteArray())
}
