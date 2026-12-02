package com.pad.dishmatch.features.autentificacion.domain.usecase

import com.pad.dishmatch.core.seguridad.Passwords
import com.pad.dishmatch.features.autentificacion.domain.model.Cuenta
import com.pad.dishmatch.features.autentificacion.domain.repository.AuthRepository

/**
 * Caso de uso: entrar con un correo y una contraseña.
 *
 * El mensaje de error es el mismo cuando la cuenta no existe y cuando la
 * contraseña no coincide. Es a propósito: si fueran distintos, cualquiera
 * podría averiguar qué correos están registrados probándolos uno a uno.
 */
class IniciarSesionUseCase(
    private val repository: AuthRepository
) {

    suspend operator fun invoke(email: String, password: String): Result<Cuenta> {
        val correo = email.trim().lowercase()
        val cuenta = repository.buscarPorEmail(correo)

        if (cuenta == null || !Passwords.coincide(password, cuenta.sal, cuenta.hashPassword)) {
            return Result.failure(IllegalArgumentException("Correo o contraseña incorrectos"))
        }

        repository.recordarSesion(correo)
        return Result.success(cuenta)
    }
}
