package com.pad.dishmatch.features.mapa.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pad.dishmatch.features.mapa.domain.model.PuntoMapa
import com.pad.dishmatch.features.mapa.domain.usecase.FiltrarPuntosPorDistanciaUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel del mapa.
 *
 * Recibe el caso de uso del contenedor. Antes se construía él mismo un
 * MapaRepositoryImpl como parámetro por defecto, que es la dependencia de
 * presentation a data que no puede existir.
 */
class MapaViewModel(
    private val filtrarPuntosPorDistanciaUseCase: FiltrarPuntosPorDistanciaUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MapaState())
    val state: StateFlow<MapaState> = _state.asStateFlow()

    // Los puntos ya no se pueden pedir en el constructor, porque leerlos es
    // una operación suspend. Se cargan al nacer el ViewModel, con el radio
    // que trae el estado por defecto
    init {
        cargarPuntos(_state.value.filtroDistanciaMax)
    }

    fun onAction(action: MapaAction) {
        when (action) {
            is MapaAction.SeleccionarPunto ->
                _state.update { it.copy(puntoSeleccionado = action.punto) }

            is MapaAction.DeseleccionarPunto ->
                _state.update { it.copy(puntoSeleccionado = null) }

            is MapaAction.CambiarFiltroDistancia -> cargarPuntos(action.distanciaMetros)
        }
    }

    private fun cargarPuntos(metros: Int) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            filtrarPuntosPorDistanciaUseCase(metros)
                .onSuccess { puntos -> mostrar(metros, puntos) }
                .onFailure {
                    // Un radio inválido deja el mapa como estaba: es mejor que
                    // enseñarlo vacío sin explicar por qué
                    _state.update { estado -> estado.copy(isLoading = false) }
                }
        }
    }

    /**
     * Enseña los puntos que han entrado en el radio.
     *
     * Si el punto que estaba abierto sigue dentro, se queda abierto. Antes se
     * seleccionaba siempre el primero, así que cambiar de radio te cerraba el
     * punto que estabas mirando aunque no hubiera desaparecido.
     */
    private fun mostrar(metros: Int, puntos: List<PuntoMapa>) {
        _state.update { estado ->
            val abiertoSigueDentro = puntos.any { it.id == estado.puntoSeleccionado?.id }
            estado.copy(
                isLoading = false,
                filtroDistanciaMax = metros,
                puntos = puntos,
                puntoSeleccionado =
                    if (abiertoSigueDentro) estado.puntoSeleccionado else puntos.firstOrNull()
            )
        }
    }
}
