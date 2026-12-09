package com.pad.dishmatch.features.conocer.domain.usecase

import com.pad.dishmatch.features.conocer.domain.repository.ConocerRepository
import com.pad.dishmatch.features.miperfil.domain.model.AdjPersonas
import com.pad.dishmatch.features.restaurantes.domain.model.AdjPlato
import com.pad.dishmatch.features.miperfil.domain.model.Perfil
import com.pad.dishmatch.features.restaurantes.domain.model.Restaurante

/**
 * Caso de uso: obtener las personas que se le van a enseñar al usuario.
 *
 * Aquí estan las reglas de quién encaja con quién. Antes estaban escritas
 * dentro de la pantalla
 */
class ObtenerCandidatosUseCase(
    private val repository: ConocerRepository
) {

    /**
     * Ya no se descarta a nadie por los gustos: se ordena de más a menos
     * coincidencias. Cada gusto en común suma un punto.
     *
     *usarPerfil si está activo, los gustos con los que se compara son
     *   los del perfil y se ignoran los chips manuales.
     * restaurante si ya se ha elegido local, solo pasan las personas a
     *   las que les gusta ese estilo de restaurante.
     */
    suspend operator fun invoke(
        miPerfil: Perfil,
        restaurante: Restaurante?,
        usarPerfil: Boolean,
        filtrosDieta: Set<AdjPlato>,
        filtrosPersonalidad: Set<AdjPersonas>
    ): Result<List<Perfil>> {

        val candidatos = repository.obtenerCandidatos()

        if (candidatos.isEmpty()) {
            return Result.failure(IllegalStateException("No hay personas disponibles ahora mismo"))
        }

        // Con que se compara a cada persona
        val dietaBuscada = if (usarPerfil) miPerfil.dieta else filtrosDieta
        val personalidadBuscada = if (usarPerfil) miPerfil.busco else filtrosPersonalidad

        //el local ya está elegido
        val disponibles = if (restaurante == null) {
            candidatos
        } else {
            candidatos.filter { candidato ->
                candidato.estilosRestaurante.any { it in restaurante.estilosRestaurante }
            }
        }

        // sortedByDescending es estable: con 0 coincidencias para todos,
        // el orden original no cambia
        val ordenados = disponibles.sortedByDescending { candidato ->
            (candidato.dieta intersect dietaBuscada).size +
                    (candidato.personalidad intersect personalidadBuscada).size
        }

        return Result.success(ordenados)
    }
}