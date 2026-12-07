package com.pad.dishmatch.features.restaurantes.presentation

import com.pad.dishmatch.features.restaurantes.domain.model.AdjPlato
import com.pad.dishmatch.features.miperfil.domain.model.Perfil
import com.pad.dishmatch.features.restaurantes.domain.model.Plato
import com.pad.dishmatch.features.restaurantes.domain.model.Restaurante

/** Lo que necesita la pantalla del plato recomendado. */
data class RecomendacionPlatoState(
    val cargando: Boolean = false,
    val miPerfil: Perfil = Perfil(),
    val persona: Perfil? = null,
    val restaurante: Restaurante? = null,
    val platoRecomendado: Plato? = null,
    val error: String? = null
) {
    /** Los demás platos de la carta, sin repetir el recomendado. */
    val otrosPlatos: List<Plato>
        get() = restaurante?.carta?.filter { it != platoRecomendado } ?: emptyList()

    /** Por qué se recomienda ese plato: las etiquetas que encajan con la dieta. */
    val motivos: List<AdjPlato>
        get() = platoRecomendado?.tipo
            ?.filter { it in miPerfil.dieta }
            ?: emptyList()
}
