package com.pad.dishmatch.features.mapa.presentation

import com.pad.dishmatch.features.mapa.domain.model.PuntoMapa

// Acciones que el usuario puede realizar en la pantalla del mapa
sealed interface MapaAction {
    data class SeleccionarPunto(val punto: PuntoMapa) : MapaAction
    data object DeseleccionarPunto : MapaAction
    data class CambiarFiltroDistancia(val distanciaMetros: Int) : MapaAction
}
