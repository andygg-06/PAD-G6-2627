package com.pad.dishmatch.features.restaurantes.domain.usecase

import com.pad.dishmatch.model.AdjPlato
import com.pad.dishmatch.model.Plato
import com.pad.dishmatch.model.Restaurante

/**
 * Caso de uso: elegir el plato de la carta que mejor encaja con una dieta.
 *
 * Antes era una función suelta en domain. Pasarla a caso de uso es lo que
 * permite que el contenedor se la entregue al ViewModel como cualquier otra
 * dependencia, en vez de que la pantalla la llame por su cuenta.
 *
 * No necesita repositorio: trabaja sobre la carta del local que ya se ha
 * elegido, así que no tiene que pedirle nada a nadie.
 */
class RecomendarPlatoUseCase {

    /**
     * Devuelve el plato con más etiquetas en común con la dieta. Sin dieta
     * guardada, el primero de la carta: es la recomendación de la casa.
     */
    suspend operator fun invoke(
        restaurante: Restaurante?,
        dieta: Set<AdjPlato>
    ): Result<Plato> {

        if (restaurante == null) {
            return Result.failure(IllegalStateException("No hay ningún local elegido"))
        }
        if (restaurante.carta.isEmpty()) {
            return Result.failure(IllegalStateException("Este local todavía no tiene carta"))
        }

        if (dieta.isEmpty()) {
            return Result.success(restaurante.carta.first())
        }

        val mejor = restaurante.carta.maxByOrNull { plato ->
            plato.tipo.count { it in dieta }
        }

        return if (mejor != null) {
            Result.success(mejor)
        } else {
            Result.failure(IllegalStateException("No se ha podido recomendar ningún plato"))
        }
    }
}
