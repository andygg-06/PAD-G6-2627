package com.pad.dishmatch.features.ajustes.data.repository

import com.pad.dishmatch.features.ajustes.domain.model.Ajustes
import com.pad.dishmatch.features.ajustes.domain.repository.AjustesRepository

/**
 * Preferencias guardadas en memoria.
 *
 * Al cerrar la aplicación se pierden y se vuelve a los valores por defecto.
 * Es una limitación conocida: para que duren habría que escribirlas con
 * multiplatform-settings, igual que hace AuthRepositoryImpl con las cuentas.
 * Como el contrato ya es `suspend`, ese cambio se queda dentro de esta clase.
 */
class AjustesRepositoryImpl : AjustesRepository {

    private var ajustesActuales = Ajustes()

    override suspend fun obtenerAjustes(): Ajustes = ajustesActuales

    override suspend fun guardarAjustes(ajustes: Ajustes) {
        ajustesActuales = ajustes
    }
}
