package com.pad.dishmatch.features.ajustes.data.repository

import com.pad.dishmatch.core.corrutinas.dispatcherDeEntradaSalida
import com.pad.dishmatch.features.ajustes.domain.model.Ajustes
import com.pad.dishmatch.features.ajustes.domain.model.Idiomas
import com.pad.dishmatch.features.ajustes.domain.repository.AjustesRepository
import com.russhwolf.settings.Settings
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Preferencias guardadas en el almacenamiento del dispositivo.
 *
 * Usa multiplatform-settings y kotlinx.serialization, igual que
 * AuthRepositoryImpl hace con las cuentas: los ajustes se guardan como un solo
 * JSON bajo una clave. Antes vivían en una variable en memoria y al cerrar la
 * aplicación se volvía al tema claro aunque el usuario hubiera elegido oscuro.
 *
 * La lectura y la escritura salen del hilo principal, que es lo que pide el
 * tema 9 para la entrada y salida. El dispatcher concreto lo decide cada
 * plataforma en core/corrutinas, porque Dispatchers.IO no existe en js ni en
 * wasmJs. El contrato del repositorio ya era suspend, así que este cambio no
 * sale de esta clase: ni los casos de uso ni el ViewModel se enteran.
 */
class AjustesRepositoryImpl(
    private val settings: Settings = Settings()
) : AjustesRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun obtenerAjustes(): Ajustes = withContext(dispatcherDeEntradaSalida) {
        val texto = settings.getStringOrNull(KEY_AJUSTES) ?: return@withContext Ajustes()
        try {
            val leidos = json.decodeFromString<Ajustes>(texto)
            leidos.copy(idioma = Idiomas.normalizar(leidos.idioma))
        } catch (_: Exception) {
            // Si lo guardado no se puede leer, por ejemplo porque una versión
            // anterior escribió otro formato, se vuelve a los valores por
            // defecto en lugar de dejar la aplicación sin arrancar
            Ajustes()
        }
    }

    override suspend fun guardarAjustes(ajustes: Ajustes) = withContext(dispatcherDeEntradaSalida) {
        settings.putString(KEY_AJUSTES, json.encodeToString(ajustes))
    }

    private companion object {
        const val KEY_AJUSTES = "ajustes"
    }
}
