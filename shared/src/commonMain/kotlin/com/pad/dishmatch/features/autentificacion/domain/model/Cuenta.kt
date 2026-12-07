package com.pad.dishmatch.features.autentificacion.domain.model

import com.pad.dishmatch.features.miperfil.domain.model.Perfil
import kotlinx.serialization.Serializable

/**
 * Una cuenta de usuario.
 *
 * La contraseña no se guarda en claro: se guardan la sal y el resumen que sale
 * de combinarla con la contraseña. Para comprobar un inicio de sesión se vuelve
 * a calcular el resumen y se comparan los dos.
 *
 * El consentimiento de salud se guarda con la cuenta porque sin él no se puede
 * conservar la dieta del perfil.
 *
 * Aquí ya no está ResultadoAuth: los casos de uso devuelven Result<Cuenta>,
 * que es lo que usa el resto de la aplicación y lo que enseñan las
 * diapositivas. Tener dos formas distintas de decir "ha ido bien o ha ido mal"
 * solo confundía.
 */
@Serializable
data class Cuenta(
    val email: String,
    val sal: String,
    val hashPassword: String,
    val consentimientoSalud: Boolean,
    val perfil: Perfil
)
