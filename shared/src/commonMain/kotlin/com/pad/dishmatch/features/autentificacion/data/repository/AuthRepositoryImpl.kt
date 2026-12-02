package com.pad.dishmatch.features.autentificacion.data.repository

import com.pad.dishmatch.core.corrutinas.dispatcherDeEntradaSalida
import com.pad.dishmatch.features.autentificacion.domain.model.Cuenta
import com.pad.dishmatch.features.autentificacion.domain.repository.AuthRepository
import com.russhwolf.settings.Settings
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Cuentas y sesión guardadas en el almacenamiento del dispositivo.
 *
 * Las cuentas se guardan como una sola lista en JSON bajo una clave, y la
 * sesión abierta como el correo de quien ha entrado.
 *
 * Todo pasa por dispatcherDeEntradaSalida: antes estos métodos escribían en
 * disco desde el hilo principal, que es justo lo que el tema 9 dice que no hay
 * que hacer.
 *
 * Aquí ya no se valida nada ni se calculan resúmenes de contraseñas. Esta
 * clase solo sabe guardar y leer.
 */
class AuthRepositoryImpl(
    private val settings: Settings = Settings()
) : AuthRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun buscarPorEmail(email: String): Cuenta? =
        withContext(dispatcherDeEntradaSalida) {
            leerCuentas().firstOrNull { it.email == email }
        }

    override suspend fun anadirCuenta(cuenta: Cuenta) =
        withContext(dispatcherDeEntradaSalida) {
            escribirCuentas(leerCuentas() + cuenta)
        }

    override suspend fun actualizarCuenta(cuenta: Cuenta) =
        withContext(dispatcherDeEntradaSalida) {
            escribirCuentas(
                leerCuentas().map { if (it.email == cuenta.email) cuenta else it }
            )
        }

    override suspend fun cuentaActual(): Cuenta? =
        withContext(dispatcherDeEntradaSalida) {
            val correo = settings.getStringOrNull(KEY_SESION) ?: return@withContext null
            leerCuentas().firstOrNull { it.email == correo }
        }

    override suspend fun recordarSesion(email: String) =
        withContext(dispatcherDeEntradaSalida) {
            settings.putString(KEY_SESION, email)
        }

    override suspend fun olvidarSesion() =
        withContext(dispatcherDeEntradaSalida) {
            settings.remove(KEY_SESION)
        }

    private fun leerCuentas(): List<Cuenta> {
        val texto = settings.getStringOrNull(KEY_CUENTAS) ?: return emptyList()
        return try {
            json.decodeFromString(texto)
        } catch (_: Exception) {
            // Si lo guardado no se puede leer se empieza de cero, en lugar de
            // dejar la aplicación sin arrancar
            emptyList()
        }
    }

    private fun escribirCuentas(cuentas: List<Cuenta>) {
        settings.putString(KEY_CUENTAS, json.encodeToString(cuentas))
    }

    private companion object {
        const val KEY_CUENTAS = "cuentas"
        const val KEY_SESION = "sesion"
    }
}
