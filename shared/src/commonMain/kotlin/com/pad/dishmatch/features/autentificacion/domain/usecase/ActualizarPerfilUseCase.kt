package com.pad.dishmatch.features.autentificacion.domain.usecase

import com.pad.dishmatch.features.autentificacion.domain.model.Cuenta
import com.pad.dishmatch.features.autentificacion.domain.repository.AuthRepository
import com.pad.dishmatch.features.miperfil.domain.model.Perfil

/**
 * Caso de uso: guardar los cambios del perfil en la cuenta abierta.
 *
 * Mantiene la regla del consentimiento también al editar: si el usuario no lo
 * dio, la dieta no se guarda aunque llegue rellena. Antes esa comprobación
 * solo se hacía al registrarse, así que se podía colar al editar el perfil.
 */
class ActualizarPerfilUseCase(
    private val repository: AuthRepository
) {

    suspend operator fun invoke(perfil: Perfil): Result<Cuenta> {
        val actual = repository.cuentaActual()
            ?: return Result.failure(IllegalStateException("No hay ninguna sesión abierta"))

        val perfilPermitido =
            if (actual.consentimientoSalud) perfil else perfil.copy(dieta = emptySet())

        val actualizada = actual.copy(perfil = perfilPermitido)
        repository.actualizarCuenta(actualizada)
        return Result.success(actualizada)
    }
}
