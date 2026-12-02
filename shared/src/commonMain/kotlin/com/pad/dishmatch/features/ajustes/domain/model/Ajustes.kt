package com.pad.dishmatch.features.ajustes.domain.model

/**
 * Preferencias del usuario.
 *
 * Es un modelo de dominio: describe qué se puede configurar, sin saber nada
 * de dónde se guarda ni de cómo se dibuja la pantalla de ajustes.
 */
data class Ajustes(
    val temaOscuro: Boolean = false,
    val notificacionesHabilitadas: Boolean = true,
    val idioma: String = "Español",
    val radioBusquedaKm: Float = 5.0f,
    val avisosCitas: Boolean = true
)
