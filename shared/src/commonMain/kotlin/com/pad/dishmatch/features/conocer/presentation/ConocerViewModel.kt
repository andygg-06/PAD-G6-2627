package com.pad.dishmatch.features.conocer.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pad.dishmatch.features.conocer.domain.usecase.ObtenerCandidatosUseCase
import com.pad.dishmatch.features.conocer.domain.usecase.ProponerQuedadaUseCase
import com.pad.dishmatch.features.miperfil.domain.model.Perfil
import com.pad.dishmatch.features.restaurantes.domain.model.Restaurante
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de "conocer gente".
 *
 * Recibe casos de uso, nunca repositorios: así esta clase no sabe si los datos
 * vienen de la red o de una lista de ejemplo. Todas las llamadas se hacen
 * dentro de viewModelScope, de modo que si algún día tardan no se congela la
 * interfaz y se cancelan solas al cerrar la pantalla.
 */
class ConocerViewModel(
    private val obtenerCandidatosUseCase: ObtenerCandidatosUseCase,
    private val proponerQuedadaUseCase: ProponerQuedadaUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ConocerState())
    val state: StateFlow<ConocerState> = _state.asStateFlow()

    // Con quién y dónde se está buscando. Lo fija la pantalla al abrirse.
    private var miPerfil: Perfil = Perfil()
    private var restaurante: Restaurante? = null

    /** La llama la pantalla al abrirse y cada vez que cambia el restaurante. */
    fun cargar(miPerfil: Perfil, restaurante: Restaurante?) {
        this.miPerfil = miPerfil
        this.restaurante = restaurante
        _state.update { it.copy(miPerfil = miPerfil) }
        buscarCandidatos()
    }

    fun onAction(action: ConocerAction) {
        when (action) {
            ConocerAction.Pasar ->
                _state.update { it.copy(indice = it.indice + 1, error = null) }

            ConocerAction.VolverAVer ->
                _state.update { it.copy(indice = 0, error = null) }

            is ConocerAction.CambiarUsarPerfil -> {
                _state.update { it.copy(usarPerfil = action.usar) }
                buscarCandidatos()
            }

            is ConocerAction.AlternarFiltroDieta -> {
                _state.update {
                    val d = it.filtrosDieta
                    it.copy(filtrosDieta = if (action.dieta in d) d - action.dieta else d + action.dieta)
                }
                buscarCandidatos()
            }

            is ConocerAction.AlternarFiltroPersonalidad -> {
                _state.update {
                    val p = it.filtrosPersonalidad
                    it.copy(
                        filtrosPersonalidad = if (action.personalidad in p) p - action.personalidad
                        else p + action.personalidad
                    )
                }
                buscarCandidatos()
            }

            is ConocerAction.Quedar -> proponerQuedada(action.persona)
        }
    }

    /** Avisa de que ya se ha navegado, para no repetir la navegación. */
    fun quedadaGestionada() {
        _state.update { it.copy(quedadaConfirmada = null) }
    }

    private fun buscarCandidatos() {
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }

            val estado = _state.value
            obtenerCandidatosUseCase(
                miPerfil = miPerfil,
                restaurante = restaurante,
                usarPerfil = estado.usarPerfil,
                filtrosDieta = estado.filtrosDieta,
                filtrosPersonalidad = estado.filtrosPersonalidad
            )
                .onSuccess { lista ->
                    // Al cambiar de filtro se vuelve a empezar por el primero
                    _state.update { it.copy(cargando = false, candidatos = lista, indice = 0) }
                }
                .onFailure { excepcion ->
                    _state.update {
                        it.copy(cargando = false, candidatos = emptyList(), error = excepcion.message)
                    }
                }
        }
    }

    private fun proponerQuedada(persona: Perfil) {
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }

            proponerQuedadaUseCase(persona.id)
                .onSuccess {
                    _state.update { it.copy(cargando = false, quedadaConfirmada = persona) }
                }
                .onFailure { excepcion ->
                    _state.update { it.copy(cargando = false, error = excepcion.message) }
                }
        }
    }
}
