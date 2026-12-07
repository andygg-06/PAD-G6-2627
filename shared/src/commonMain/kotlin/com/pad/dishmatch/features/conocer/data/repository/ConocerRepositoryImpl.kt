package com.pad.dishmatch.features.conocer.data.repository

import com.pad.dishmatch.features.conocer.domain.repository.ConocerRepository
import com.pad.dishmatch.features.miperfil.domain.model.AdjPersonas
import com.pad.dishmatch.features.miperfil.domain.model.Perfil
import com.pad.dishmatch.features.restaurantes.domain.model.AdjPlato
import com.pad.dishmatch.features.restaurantes.domain.model.AdjRestaurante

/**
 * Implementación del repositorio de "conocer gente".
 *
 * Es la única clase que sabe de dónde salen realmente los datos. De momento son
 * perfiles de ejemplo incluidos en la aplicación; cuando exista el servidor,
 * solo hay que cambiar el cuerpo de estos dos métodos y nada más se entera.
 */
class ConocerRepositoryImpl : ConocerRepository {

    private val candidatos = listOf(
        Perfil(
            id = "c1", nombre = "Laura M.", edad = 21,
            biografia = "Fanática del ramen y la comida asiática.",
            personalidad = setOf(AdjPersonas.FIESTERO, AdjPersonas.ROMANTICO),
            dieta = setOf(AdjPlato.VEGETARIANO, AdjPlato.SALUDABLE),
            estilosRestaurante = setOf(AdjRestaurante.URBANO, AdjRestaurante.ELEGANTE)
        ),
        Perfil(
            id = "c2", nombre = "Carlos G.", edad = 23,
            biografia = "Busco sitios con platos altos en proteína.",
            personalidad = setOf(AdjPersonas.ALTO),
            dieta = setOf(AdjPlato.PROTEINA, AdjPlato.INTOLERANTE_LACTOSA),
            estilosRestaurante = setOf(AdjRestaurante.URBANO, AdjRestaurante.TRADICIONAL)
        ),
        Perfil(
            id = "c3", nombre = "Elena R.", edad = 20,
            biografia = "Vegana estricta, busco cafeterías chulas.",
            personalidad = setOf(AdjPersonas.ROMANTICO),
            dieta = setOf(AdjPlato.VEGANO, AdjPlato.SALUDABLE),
            estilosRestaurante = setOf(AdjRestaurante.ELEGANTE)
        )
    )

    override suspend fun obtenerCandidatos(): List<Perfil> = candidatos

    override suspend fun proponerQuedada(personaId: String): Boolean {
        // Aquí se enviaría la propuesta al servidor. Sin servidor todavía,
        // damos la propuesta por registrada.
        return true
    }
}
