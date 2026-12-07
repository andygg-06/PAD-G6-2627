package com.pad.dishmatch.features.autentificacion.domain.usecase

import com.pad.dishmatch.core.seguridad.Passwords
import com.pad.dishmatch.features.autentificacion.domain.model.Cuenta
import com.pad.dishmatch.features.autentificacion.domain.repository.AuthRepository
import com.pad.dishmatch.features.miperfil.domain.model.Perfil

/**
 * Caso de uso: crear una cuenta nueva y dejarla con la sesión abierta.
 *
 * Aquí viven las reglas del registro, que antes estaban dentro del
 * repositorio: qué correo se acepta, cuánto tiene que medir la contraseña, qué
 * pasa si ese correo ya existe, y que sin consentimiento no se guarda la dieta.
 */
class RegistrarUseCase(
    private val repository: AuthRepository
) {

    suspend operator fun invoke(
        email: String,
        password: String,
        perfil: Perfil,
        consentimientoSalud: Boolean
    ): Result<Cuenta> {

        val correo = email.trim().lowercase()

        if (perfil.nombre.isBlank()) {
            return Result.failure(IllegalArgumentException("Escribe tu nombre"))
        }
        if ('@' !in correo || '.' !in correo.substringAfter('@')) {
            return Result.failure(IllegalArgumentException("Correo no válido"))
        }
        if (password.length < LONGITUD_MINIMA) {
            return Result.failure(
                IllegalArgumentException("La contraseña debe tener al menos $LONGITUD_MINIMA caracteres")
            )
        }
        if (repository.buscarPorEmail(correo) != null) {
            return Result.failure(IllegalStateException("Ya existe una cuenta con ese correo"))
        }

        val sal = Passwords.nuevaSal()
        val cuenta = Cuenta(
            email = correo,
            sal = sal,
            hashPassword = Passwords.resumen(password, sal),
            consentimientoSalud = consentimientoSalud,
            // Sin consentimiento no se guarda información de salud
            perfil = if (consentimientoSalud) perfil else perfil.copy(dieta = emptySet())
        )

        repository.anadirCuenta(cuenta)
        repository.recordarSesion(correo)
        return Result.success(cuenta)
    }

    private companion object {
        const val LONGITUD_MINIMA = 8
    }
}
