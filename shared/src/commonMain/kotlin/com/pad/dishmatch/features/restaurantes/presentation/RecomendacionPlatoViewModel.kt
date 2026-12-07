package com.pad.dishmatch.features.restaurantes.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pad.dishmatch.features.restaurantes.domain.usecase.RecomendarPlatoUseCase
import com.pad.dishmatch.features.miperfil.domain.model.Perfil
import com.pad.dishmatch.features.restaurantes.domain.model.Restaurante
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla del plato recomendado.
 *
 * La recomendación la calcula el caso de uso, no la pantalla: así la regla de
 * "qué plato encaja mejor" se puede cambiar o ampliar en un único sitio.
 */
class RecomendacionPlatoViewModel(
    private val recomendarPlatoUseCase: RecomendarPlatoUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(RecomendacionPlatoState())
    val state: StateFlow<RecomendacionPlatoState> = _state.asStateFlow()

    /** La llama la pantalla al abrirse con el plan que se está montando. */
    fun cargar(miPerfil: Perfil, persona: Perfil?, restaurante: Restaurante?) {
        _state.update {
            it.copy(miPerfil = miPerfil, persona = persona, restaurante = restaurante)
        }

        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }

            recomendarPlatoUseCase(restaurante = restaurante, dieta = miPerfil.dieta)
                .onSuccess { plato ->
                    _state.update { it.copy(cargando = false, platoRecomendado = plato) }
                }
                .onFailure { excepcion ->
                    _state.update {
                        it.copy(cargando = false, platoRecomendado = null, error = excepcion.message)
                    }
                }
        }
    }
}
