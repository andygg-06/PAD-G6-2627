package com.pad.dishmatch.features.ajustes.domain.repository

import com.pad.dishmatch.features.ajustes.domain.model.Ajustes

/**
 * Contrato de acceso a las preferencias.
 *
 * Vive en domain y la implementación en data: así los casos de uso dependen
 * de esta interfaz y no de dónde estén guardadas de verdad las preferencias.
 *
 * Los métodos son `suspend` aunque hoy la implementación sea inmediata: el
 * día que las preferencias se guarden en disco, la firma no cambia y no hay
 * que tocar ni los casos de uso ni el ViewModel.
 */
interface AjustesRepository {
    suspend fun obtenerAjustes(): Ajustes
    suspend fun guardarAjustes(ajustes: Ajustes)
}
