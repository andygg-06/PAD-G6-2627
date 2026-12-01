package com.pad.dishmatch.features.conocer.domain.usecase

import com.pad.dishmatch.features.conocer.domain.repository.ConocerRepository

/**
 * Caso de uso: proponerle una quedada a una persona concreta.
 *
 * Devuelve un Result para que la pantalla pueda distinguir entre "enviada" y
 * "no se ha podido enviar" sin saber por qué ha fallado ni a quién se le pidió.
 */
class ProponerQuedadaUseCase(
    private val repository: ConocerRepository
) {

    suspend operator fun invoke(personaId: String): Result<Boolean> {
        if (personaId.isBlank()) {
            return Result.failure(IllegalArgumentException("Persona no válida"))
        }

        val registrada = repository.proponerQuedada(personaId)

        return if (registrada) {
            Result.success(true)
        } else {
            Result.failure(IllegalStateException("No se ha podido enviar la propuesta"))
        }
    }
}
