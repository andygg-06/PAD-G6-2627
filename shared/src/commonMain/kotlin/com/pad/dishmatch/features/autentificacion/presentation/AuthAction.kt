package com.pad.dishmatch.features.autentificacion.presentation

import com.pad.dishmatch.features.miperfil.domain.model.Perfil

// Acciones de inicio de sesión, registro y gestión de cuenta
sealed interface AuthAction {
    data class IniciarSesion(val email: String, val password: String) : AuthAction
    data class Registrar(
        val nombre: String,
        val email: String,
        val password: String,
        val consentimientoSalud: Boolean
    ) : AuthAction
    data class GuardarPerfil(val perfil: Perfil) : AuthAction
    data object CerrarSesion : AuthAction
    data object LimpiarError : AuthAction
}
