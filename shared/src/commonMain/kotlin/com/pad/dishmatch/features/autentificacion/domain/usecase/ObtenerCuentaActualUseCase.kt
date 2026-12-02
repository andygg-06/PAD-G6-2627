package com.pad.dishmatch.features.autentificacion.domain.usecase

import com.pad.dishmatch.features.autentificacion.domain.model.Cuenta
import com.pad.dishmatch.features.autentificacion.domain.repository.AuthRepository

/**
 * Caso de uso: quién tiene la sesión abierta, si es que hay alguien.
 *
 * Lo llama el ViewModel al arrancar para saber si hay que enseñar el login o
 * entrar directo. Devolver null no es un fallo: significa que nadie ha
 * iniciado sesión todavía.
 */
class ObtenerCuentaActualUseCase(
    private val repository: AuthRepository
) {

    suspend operator fun invoke(): Result<Cuenta?> {
        return Result.success(repository.cuentaActual())
    }
}
