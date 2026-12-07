package com.pad.dishmatch.features.restaurantes.domain.usecase

import com.pad.dishmatch.features.restaurantes.domain.repository.RestauranteRepository
import com.pad.dishmatch.features.restaurantes.domain.model.Restaurante

/**
 * Caso de uso: dar de alta un local nuevo.
 *
 * Comprueba lo mínimo antes de guardar. Estas validaciones viven aquí y no en
 * el formulario para que valgan igual venga el local de donde venga.
 */
class AgregarRestauranteUseCase(
    private val repository: RestauranteRepository
) {

    suspend operator fun invoke(restaurante: Restaurante): Result<Unit> {
        if (restaurante.nom.isBlank()) {
            return Result.failure(IllegalArgumentException("El local necesita un nombre"))
        }
        if (restaurante.precioMin > restaurante.precioMax) {
            return Result.failure(IllegalArgumentException("El precio mínimo no puede superar al máximo"))
        }

        repository.agregarRestaurante(restaurante)
        return Result.success(Unit)
    }
}
