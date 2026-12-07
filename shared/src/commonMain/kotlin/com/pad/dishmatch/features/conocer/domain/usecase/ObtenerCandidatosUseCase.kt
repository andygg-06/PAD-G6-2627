package com.pad.dishmatch.features.conocer.domain.usecase

import com.pad.dishmatch.features.conocer.domain.repository.ConocerRepository
import com.pad.dishmatch.features.miperfil.domain.model.AdjPersonas
import com.pad.dishmatch.features.restaurantes.domain.model.AdjPlato
import com.pad.dishmatch.features.miperfil.domain.model.Perfil
import com.pad.dishmatch.features.restaurantes.domain.model.Restaurante

/**
 * Caso de uso: obtener las personas que se le van a enseñar al usuario.
 *
 * Aquí viven las reglas de quién encaja con quién. Antes estaban escritas
 * dentro de la pantalla, que es donde no deben estar: la pantalla solo dibuja,
 * y las reglas tienen que poder cambiarse sin tocar la interfaz.
 */
class ObtenerCandidatosUseCase(
    private val repository: ConocerRepository
) {

    /**
     * @param usarPerfil si está activo se filtra con los gustos guardados del
     *   usuario y se ignoran los filtros manuales.
     * @param restaurante si ya se ha elegido local, solo pasan las personas a
     *   las que les gusta ese estilo de restaurante.
     */
    suspend operator fun invoke(
        miPerfil: Perfil,
        restaurante: Restaurante?,
        usarPerfil: Boolean,
        filtroDieta: AdjPlato?,
        filtroPersonalidad: AdjPersonas?
    ): Result<List<Perfil>> {

        val candidatos = repository.obtenerCandidatos()

        if (candidatos.isEmpty()) {
            return Result.failure(IllegalStateException("No hay personas disponibles ahora mismo"))
        }

        val porGustos = if (usarPerfil) {
            candidatos.filter { candidato ->
                val encajaPersonalidad = miPerfil.busco.isEmpty() ||
                    candidato.personalidad.intersect(miPerfil.busco).isNotEmpty()
                val encajaDieta = miPerfil.dieta.isEmpty() ||
                    candidato.dieta.intersect(miPerfil.dieta).isNotEmpty()
                encajaPersonalidad && encajaDieta
            }
        } else {
            candidatos.filter { candidato ->
                (filtroDieta == null || filtroDieta in candidato.dieta) &&
                    (filtroPersonalidad == null || filtroPersonalidad in candidato.personalidad)
            }
        }

        // Una lista vacía después de filtrar no es un error: significa que con
        // esos filtros no encaja nadie, y eso la pantalla sabe contarlo.
        val resultado = if (restaurante == null) {
            porGustos
        } else {
            porGustos.filter { candidato ->
                candidato.estilosRestaurante.any { it in restaurante.estilosRestaurante }
            }
        }

        return Result.success(resultado)
    }
}
