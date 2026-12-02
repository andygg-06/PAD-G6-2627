package com.pad.dishmatch.features.ajustes.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pad.dishmatch.features.ajustes.domain.model.Ajustes
import com.pad.dishmatch.features.ajustes.domain.usecase.GuardarAjustesUseCase
import com.pad.dishmatch.features.ajustes.domain.usecase.ObtenerAjustesUseCase
import com.pad.dishmatch.features.ajustes.domain.usecase.RestablecerAjustesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla de ajustes.
 *
 * Recibe casos de uso del contenedor. Antes se construía él mismo un
 * AjustesRepositoryImpl por defecto, que es justo la dependencia que no puede
 * existir: presentation no debe conocer la capa de datos.
 */
class AjustesViewModel(
    private val obtenerAjustesUseCase: ObtenerAjustesUseCase,
    private val guardarAjustesUseCase: GuardarAjustesUseCase,
    private val restablecerAjustesUseCase: RestablecerAjustesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AjustesState())
    val state: StateFlow<AjustesState> = _state.asStateFlow()

    // Las preferencias ya no se pueden leer en el constructor, porque leerlas
    // es una operación suspend. Se cargan al nacer el ViewModel, como el
    // ejemplo de las diapositivas carga los ingredientes disponibles
    init {
        cargarAjustes()
    }

    private fun cargarAjustes() {
        viewModelScope.launch {
            obtenerAjustesUseCase()
                .onSuccess { ajustes ->
                    _state.update { it.copy(ajustes = ajustes, error = null) }
                }
                .onFailure { excepcion ->
                    _state.update { it.copy(error = excepcion.message) }
                }
        }
    }

    fun onAction(action: AjustesAction) {
        when (action) {
            is AjustesAction.CambiarTemaOscuro ->
                cambiar { it.copy(temaOscuro = action.activado) }

            is AjustesAction.CambiarNotificaciones ->
                cambiar { it.copy(notificacionesHabilitadas = action.activadas) }

            is AjustesAction.CambiarAvisosCitas ->
                cambiar { it.copy(avisosCitas = action.activados) }

            is AjustesAction.CambiarIdioma ->
                cambiar { it.copy(idioma = action.idioma) }

            is AjustesAction.CambiarRadioBusqueda ->
                cambiar { it.copy(radioBusquedaKm = action.radioKm) }

            is AjustesAction.RestablecerValores -> restablecer()
        }
    }

    /**
     * Aplica un cambio y lo guarda.
     *
     * El estado se actualiza antes de guardar para que el interruptor de la
     * pantalla responda al dedo sin esperar. Si el caso de uso corrige el
     * valor, por ejemplo recortando el radio, se vuelve a escribir con el
     * valor que de verdad ha quedado guardado.
     */
    private fun cambiar(transformacion: (Ajustes) -> Ajustes) {
        val solicitados = transformacion(_state.value.ajustes)
        _state.update { it.copy(ajustes = solicitados, error = null) }

        viewModelScope.launch {
            guardarAjustesUseCase(solicitados)
                .onSuccess { guardados ->
                    _state.update { it.copy(ajustes = guardados) }
                }
                .onFailure { excepcion ->
                    _state.update { it.copy(error = excepcion.message) }
                }
        }
    }

    private fun restablecer() {
        viewModelScope.launch {
            restablecerAjustesUseCase()
                .onSuccess { porDefecto ->
                    _state.update { it.copy(ajustes = porDefecto, error = null) }
                }
                .onFailure { excepcion ->
                    _state.update { it.copy(error = excepcion.message) }
                }
        }
    }
}
