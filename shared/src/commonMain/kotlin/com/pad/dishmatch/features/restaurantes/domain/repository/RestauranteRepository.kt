package com.pad.dishmatch.features.restaurantes.domain.repository

import com.pad.dishmatch.features.restaurantes.domain.model.Restaurante

/**
 * Interfaz del repositorio de locales.
 *
 * Igual que en el resto de features, vive en domain y no sabe de dónde salen
 * los datos. Los métodos son `suspend` porque el día que detrás haya una
 * llamada al servidor no debe quedarse la pantalla congelada esperando.
 */
interface RestauranteRepository {

    /** Todos los locales disponibles, sin filtrar. */
    suspend fun obtenerRestaurantes(): List<Restaurante>

    /** Da de alta un local nuevo. */
    suspend fun agregarRestaurante(restaurante: Restaurante)
}
