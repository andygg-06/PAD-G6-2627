package com.pad.dishmatch.features.ajustes.domain.usecase

import com.pad.dishmatch.features.ajustes.domain.model.Ajustes
import com.pad.dishmatch.features.ajustes.domain.repository.AjustesRepository

/**
 * Caso de uso: leer las preferencias guardadas.
 *
 * Lo llama el ViewModel al arrancar, para que la pantalla no empiece con los
 * valores por defecto cuando el usuario ya había elegido otros.
 */
class ObtenerAjustesUseCase(
    private val repository: AjustesRepository
) {

    suspend operator fun invoke(): Result<Ajustes> {
        return Result.success(repository.obtenerAjustes())
    }
}
