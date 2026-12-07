package com.pad.dishmatch.features.restaurantes.presentation

import com.pad.dishmatch.features.restaurantes.domain.model.AdjRestaurante
import com.pad.dishmatch.features.miperfil.domain.model.Perfil
import com.pad.dishmatch.features.restaurantes.domain.model.Restaurante

/**
 * Todo lo que la pantalla de locales necesita para dibujarse: los filtros tal
 * como están puestos, la lista ya filtrada y, si se ha abierto uno, el local
 * del que se está viendo la carta.
 */
data class RestaurantesState(
    val cargando: Boolean = false,
    val miPerfil: Perfil = Perfil(),
    val persona: Perfil? = null,

    // Filtros
    val texto: String = "",
    val estilosSeleccionados: Set<AdjRestaurante> = emptySet(),
    val precioMin: Float = 0f,
    val precioMax: Float = 50f,
    val soloAptos: Boolean = false,
    /** Si al elegir local hay que pedir después con quién quedar. */
    val luegoPersona: Boolean = false,

    val restaurantes: List<Restaurante> = emptyList(),
    /** Local cuya carta se está viendo; null es la vista de lista. */
    val abierto: Restaurante? = null,
    val error: String? = null
)
