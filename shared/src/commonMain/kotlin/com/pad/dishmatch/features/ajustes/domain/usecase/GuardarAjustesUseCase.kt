package com.pad.dishmatch.features.ajustes.domain.usecase

import com.pad.dishmatch.features.ajustes.domain.model.Ajustes
import com.pad.dishmatch.features.ajustes.domain.repository.AjustesRepository

/**
 * Caso de uso: guardar las preferencias que acaba de cambiar el usuario.
 *
 * Aquí viven las reglas de qué valores se aceptan.
 */
class GuardarAjustesUseCase(
    private val repository: AjustesRepository
) {

    suspend operator fun invoke(ajustes: Ajustes): Result<Ajustes> {
        if (ajustes.idioma.isBlank()) {
            return Result.failure(IllegalArgumentException("El idioma no puede estar vacío"))
        }

        repository.guardarAjustes(ajustes)
        return Result.success(ajustes)
    }
}
