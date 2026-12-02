package com.pad.dishmatch.features.ajustes.domain.model

import kotlinx.serialization.Serializable

/**
 * Preferencias del usuario.
 *
 * Es un modelo de dominio: describe qué se puede configurar, sin saber nada
 * de dónde se guarda ni de cómo se dibuja la pantalla de ajustes.
 *
 * Lleva @Serializable para que el repositorio pueda guardarlo como JSON. Los
 * valores por defecto de cada campo también son los que se usan cuando todavía
 * no hay nada guardado, y los que deja «Restablecer valores».
 */
@Serializable
data class Ajustes(
    val temaOscuro: Boolean = false,
    val notificacionesHabilitadas: Boolean = true,
    val idioma: String = "Español",
    val avisosCitas: Boolean = true
)
