package com.pad.dishmatch.features.autentificacion.presentation

import com.pad.dishmatch.features.autentificacion.domain.model.Cuenta

/**
 * Estado de la autenticación.
 *
 * `comprobandoSesion` arranca en true y es importante: saber si hay una sesión
 * abierta ahora es una operación suspend, así que durante un instante no se
 * sabe. Sin esta bandera, la aplicación enseñaría la pantalla de login a
 * alguien que ya había entrado, y se la quitaría de delante medio segundo
 * después.
 *
 * El error ya no lo guarda cada pantalla por su cuenta: viene de aquí, que es
 * donde llega el fallo del caso de uso.
 */
data class AuthState(
    val cuenta: Cuenta? = null,
    val comprobandoSesion: Boolean = true,
    val cargando: Boolean = false,
    val error: String? = null
)
