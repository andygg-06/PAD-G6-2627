package com.pad.dishmatch.features.autentificacion.domain.repository

import com.pad.dishmatch.features.autentificacion.domain.model.Cuenta

/**
 * Contrato de acceso a las cuentas y a la sesión abierta.
 *
 * Solo guarda y lee. Las reglas —qué correo vale, cuánto tiene que medir una
 * contraseña, qué pasa si el correo ya existe— han salido de aquí y viven en
 * los casos de uso, que es su sitio: antes estaban dentro de la
 * implementación, o sea en la capa de datos.
 */
interface AuthRepository {

    /** La cuenta de ese correo, o null si no hay ninguna. */
    suspend fun buscarPorEmail(email: String): Cuenta?

    suspend fun anadirCuenta(cuenta: Cuenta)

    /** Reemplaza la cuenta que tenga el mismo correo. */
    suspend fun actualizarCuenta(cuenta: Cuenta)

    /** La cuenta de la sesión abierta, o null si no hay sesión. */
    suspend fun cuentaActual(): Cuenta?

    suspend fun recordarSesion(email: String)

    suspend fun olvidarSesion()
}
