package com.pad.dishmatch.features.ajustes.domain.usecase

import com.pad.dishmatch.features.ajustes.domain.model.Ajustes
import com.pad.dishmatch.features.ajustes.domain.repository.AjustesRepository

/**
 * Caso de uso: volver a los valores por defecto.
 *
 * Es una acción de negocio propia y no un guardado cualquiera: cuáles son los
 * valores por defecto lo decide el dominio, no la pantalla. Devuelve los
 * ajustes resultantes para que el ViewModel no tenga que suponerlos.
 */
class RestablecerAjustesUseCase(
    private val repository: AjustesRepository
) {

    suspend operator fun invoke(): Result<Ajustes> {
        val porDefecto = Ajustes()
        repository.guardarAjustes(porDefecto)
        return Result.success(porDefecto)
    }
}
