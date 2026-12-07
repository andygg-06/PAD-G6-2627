package com.pad.dishmatch.features.restaurantes.presentation

import com.pad.dishmatch.features.restaurantes.domain.model.AdjRestaurante
import com.pad.dishmatch.features.restaurantes.domain.model.Restaurante

/** Todo lo que el usuario puede hacer en la pantalla de locales. */
sealed interface RestaurantesAction {
    data class CambiarTexto(val texto: String) : RestaurantesAction
    data class AlternarEstilo(val estilo: AdjRestaurante) : RestaurantesAction
    data class CambiarPrecio(val min: Float, val max: Float) : RestaurantesAction
    data class CambiarSoloAptos(val activo: Boolean) : RestaurantesAction
    data class CambiarLuegoPersona(val activo: Boolean) : RestaurantesAction
    data class AbrirCarta(val restaurante: Restaurante) : RestaurantesAction
    data object CerrarCarta : RestaurantesAction
}
