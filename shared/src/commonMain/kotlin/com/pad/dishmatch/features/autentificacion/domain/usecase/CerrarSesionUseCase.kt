package com.pad.dishmatch.features.autentificacion.domain.usecase

import com.pad.dishmatch.features.autentificacion.domain.repository.AuthRepository

/**
 * Caso de uso: salir de la cuenta.
 *
 * Solo se olvida la sesión: la cuenta y su perfil siguen guardados para la
 * próxima vez que entre.
 */
class CerrarSesionUseCase(
    private val repository: AuthRepository
) {

    suspend operator fun invoke(): Result<Unit> {
        repository.olvidarSesion()
        return Result.success(Unit)
    }
}
