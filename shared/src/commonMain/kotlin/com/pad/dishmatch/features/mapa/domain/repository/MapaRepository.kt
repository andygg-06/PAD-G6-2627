package com.pad.dishmatch.features.mapa.domain.repository

import com.pad.dishmatch.features.mapa.domain.model.PuntoMapa

/**
 * Contrato de acceso a los puntos del mapa.
 *
 * Solo da los datos. Antes tenía también filtrarPorDistancia, pero decidir qué
 * puntos entran en un radio es una regla de negocio, no una forma de leer:
 * eso vive ahora en FiltrarPuntosPorDistanciaUseCase.
 */
interface MapaRepository {
    suspend fun obtenerPuntos(): List<PuntoMapa>
}
