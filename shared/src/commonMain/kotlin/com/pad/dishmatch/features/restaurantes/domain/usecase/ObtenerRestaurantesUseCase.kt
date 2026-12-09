package com.pad.dishmatch.features.restaurantes.domain.usecase

import com.pad.dishmatch.features.restaurantes.domain.repository.RestauranteRepository
import com.pad.dishmatch.features.restaurantes.domain.model.AdjRestaurante
import com.pad.dishmatch.features.miperfil.domain.model.Perfil
import com.pad.dishmatch.features.restaurantes.domain.model.Restaurante

/**
 * Caso de uso: buscar locales aplicando los filtros de la pantalla.
 *
 * Todas estas reglas estaban escritas dentro de la pantalla. Aquí se pueden
 * cambiar sin tocar la interfaz, y la pantalla se queda solo con dibujar.
 *
 * El orden del resultado no es casual: primero salen los locales que más
 * encajan con los gustos del usuario y, si ya hay acompañante, con los de los
 * dos.
 */
class ObtenerRestaurantesUseCase(
    private val repository: RestauranteRepository
) {

    suspend operator fun invoke(
        miPerfil: Perfil,
        persona: Perfil?,
        texto: String,
        estilosSeleccionados: Set<AdjRestaurante>,
        precioMin: Float,
        precioMax: Float,
        soloAptos: Boolean
    ): Result<List<Restaurante>> {

        val restaurantes = repository.obtenerRestaurantes()

        if (restaurantes.isEmpty()) {
            return Result.failure(IllegalStateException("Todavía no hay locales dados de alta"))
        }

        //si hay acompañante, la dieta a tener en cuenta es la de los dos
        val dietas = if (persona != null) miPerfil.dieta + persona.dieta else miPerfil.dieta
        val estilosDelPerfil = miPerfil.estilosRestaurante
        //ahora va por puntos
        val filtrados = restaurantes
            .filter { texto.isBlank() || it.nom.contains(texto, ignoreCase = true) }
            .filter { it.precioMin <= precioMax && it.precioMax >= precioMin }
            .filter { local ->
                !soloAptos || (
                        (estilosDelPerfil.isEmpty() ||
                                local.estilosRestaurante.any { it in estilosDelPerfil }) &&
                                (dietas.isEmpty() ||
                                        local.carta.any { plato -> plato.tipo.any { it in dietas } })
                        )
            }
            .sortedByDescending { local ->
                // Estilos elegidos en los chips, estilos del perfil y platos aptos
                local.estilosRestaurante.count { it in estilosSeleccionados } +
                        local.estilosRestaurante.count { it in estilosDelPerfil } +
                        local.carta.count { plato -> plato.tipo.any { it in dietas } }
            }

        // Quedarse sin resultados con unos filtros concretos no es un fallo:
        // es información, y la pantalla sabe contarlo
        return Result.success(filtrados)
    }
}
