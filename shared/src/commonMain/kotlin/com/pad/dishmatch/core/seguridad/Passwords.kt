package com.pad.dishmatch.core.seguridad

import org.kotlincrypto.hash.sha2.SHA256
import kotlin.random.Random

/**
 * Cómo se protegen las contraseñas.
 *
 * Vive en `core` por la misma razón que las fechas: no es de ninguna feature en
 * concreto y es una herramienta técnica, no una regla de negocio. Antes estaba
 * dentro de AuthRepositoryImpl, y eso obligaba a que las reglas de registro y
 * de inicio de sesión vivieran también allí, en la capa de datos, porque eran
 * las únicas que podían comprobar una contraseña.
 */
object Passwords {

    /** Una sal nueva, distinta para cada cuenta. */
    fun nuevaSal(): String = Random.nextBytes(16).toHexString()

    /**
     * El resumen de una contraseña con su sal.
     *
     * La contraseña no se guarda nunca en claro: se guarda esto, y para
     * comprobarla se vuelve a calcular y se comparan los dos resúmenes.
     */
    fun resumen(password: String, sal: String): String =
        SHA256().digest((sal + password).encodeToByteArray()).toHexString()

    /** Si la contraseña escrita corresponde al resumen guardado. */
    fun coincide(password: String, sal: String, resumenGuardado: String): Boolean =
        resumen(password, sal) == resumenGuardado
}
