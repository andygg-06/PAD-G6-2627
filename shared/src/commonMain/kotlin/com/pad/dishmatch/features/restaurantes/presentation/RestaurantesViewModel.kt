package com.pad.dishmatch.features.restaurantes.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pad.dishmatch.features.restaurantes.domain.usecase.AgregarRestauranteUseCase
import com.pad.dishmatch.features.restaurantes.domain.usecase.ObtenerRestaurantesUseCase
import com.pad.dishmatch.features.miperfil.domain.model.Perfil
import com.pad.dishmatch.features.restaurantes.domain.model.Restaurante
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla de locales.
 *
 * Recibe casos de uso, nunca el repositorio. Cada vez que cambia un filtro se
 * vuelve a pedir la lista en una corrutina: la pantalla no filtra nada por su
 * cuenta, solo manda la acción y dibuja lo que le llega.
 */
class RestaurantesViewModel(
    private val obtenerRestaurantesUseCase: ObtenerRestaurantesUseCase,
    private val agregarRestauranteUseCase: AgregarRestauranteUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(RestaurantesState())
    val state: StateFlow<RestaurantesState> = _state.asStateFlow()

    /** La llama la pantalla al abrirse: fija con quién se está buscando. */
    fun cargar(miPerfil: Perfil, persona: Perfil?) {
        _state.update { it.copy(miPerfil = miPerfil, persona = persona) }
        buscar()
    }

    fun onAction(action: RestaurantesAction) {
        when (action) {
            is RestaurantesAction.CambiarTexto -> {
                _state.update { it.copy(texto = action.texto) }
                buscar()
            }

            is RestaurantesAction.AlternarEstilo -> {
                _state.update { estado ->
                    val estilos = if (action.estilo in estado.estilosSeleccionados) {
                        estado.estilosSeleccionados - action.estilo
                    } else {
                        estado.estilosSeleccionados + action.estilo
                    }
                    estado.copy(estilosSeleccionados = estilos)
                }
                buscar()
            }

            is RestaurantesAction.CambiarPrecio -> {
                _state.update { it.copy(precioMin = action.min, precioMax = action.max) }
                buscar()
            }

            is RestaurantesAction.CambiarSoloAptos -> {
                _state.update { it.copy(soloAptos = action.activo) }
                buscar()
            }

            is RestaurantesAction.CambiarLuegoPersona ->
                _state.update { it.copy(luegoPersona = action.activo) }

            is RestaurantesAction.AbrirCarta ->
                _state.update { it.copy(abierto = action.restaurante) }

            RestaurantesAction.CerrarCarta ->
                _state.update { it.copy(abierto = null) }
        }
    }

    /** Alta de un local nuevo; al terminar se refresca la lista. */
    fun agregarRestaurante(restaurante: Restaurante) {
        viewModelScope.launch {
            agregarRestauranteUseCase(restaurante)
                .onSuccess { buscar() }
                .onFailure { excepcion ->
                    _state.update { it.copy(error = excepcion.message) }
                }
        }
    }

    private fun buscar() {
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }

            val estado = _state.value
            obtenerRestaurantesUseCase(
                miPerfil = estado.miPerfil,
                persona = estado.persona,
                texto = estado.texto,
                estilosSeleccionados = estado.estilosSeleccionados,
                precioMin = estado.precioMin,
                precioMax = estado.precioMax,
                soloAptos = estado.soloAptos
            )
                .onSuccess { lista ->
                    _state.update { it.copy(cargando = false, restaurantes = lista) }
                }
                .onFailure { excepcion ->
                    _state.update {
                        it.copy(cargando = false, restaurantes = emptyList(), error = excepcion.message)
                    }
                }
        }
    }
}
