package com.pad.dishmatch.features.mapa.domain.usecase

import com.pad.dishmatch.features.mapa.domain.model.PuntoMapa
import com.pad.dishmatch.features.mapa.domain.repository.MapaRepository

/**
 * Caso de uso: los puntos que caen dentro de un radio.
 *
 * Estaba dentro del repositorio, que no es su sitio: cuáles entran y cuáles no
 * es una decisión del negocio, y el repositorio solo debería saber leer. Aquí
 * además se puede rechazar un radio imposible, cosa que antes no hacía nadie.
 */
class FiltrarPuntosPorDistanciaUseCase(
    private val repository: MapaRepository
) {

    suspend operator fun invoke(maxMetros: Int): Result<List<PuntoMapa>> {
        if (maxMetros <= 0) {
            return Result.failure(IllegalArgumentException("El radio tiene que ser mayor que cero"))
        }

        val dentroDelRadio = repository.obtenerPuntos()
            .filter { it.distanciaMetros <= maxMetros }
            .sortedBy { it.distanciaMetros }

        return Result.success(dentroDelRadio)
    }
}
