package com.pad.dishmatch.features.calendario.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pad.dishmatch.features.calendario.domain.usecase.CalcularAvisoDeCitaUseCase
import com.pad.dishmatch.features.calendario.domain.usecase.CancelarCitaUseCase
import com.pad.dishmatch.features.calendario.domain.usecase.GuardarPlanUseCase
import com.pad.dishmatch.features.calendario.domain.usecase.ObtenerCitasUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel del calendario.
 *
 * Recibe casos de uso del contenedor; ya no se construye el repositorio él
 * solo. Las tres operaciones devuelven la lista actualizada, así que después
 * de guardar o cancelar no hace falta volver a leer.
 */
class CalendarioViewModel(
    private val obtenerCitasUseCase: ObtenerCitasUseCase,
    private val guardarPlanUseCase: GuardarPlanUseCase,
    private val cancelarCitaUseCase: CancelarCitaUseCase,
    private val calcularAvisoDeCitaUseCase: CalcularAvisoDeCitaUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CalendarioState())
    val state: StateFlow<CalendarioState> = _state.asStateFlow()

    init {
        refrescar()
    }

    /** Relee las citas: la pantalla lo llama cada vez que se abre. */
    fun refrescar() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            obtenerCitasUseCase()
                .onSuccess { citas ->
                    _state.update { it.copy(isLoading = false, todasLasCitas = citas) }
                }
                .onFailure { excepcion ->
                    _state.update { it.copy(isLoading = false, error = excepcion.message) }
                }
        }
    }

    /**
     * Guarda el plan que el usuario acaba de confirmar.
     *
     * @param onGuardado se ejecuta solo si de verdad se ha guardado, y recibe
     *   cuántos segundos faltan para avisar de esa cita. Así quien llama puede
     *   programar el recordatorio y navegar sin arriesgarse a hacerlo cuando el
     *   guardado ha fallado. Si la cita no admite aviso llega null.
     */
    fun guardarPlan(
        personaNombre: String,
        restauranteNombre: String,
        ubicacion: String,
        dia: Int,
        mes: Int,
        anio: Int,
        hora: String,
        onGuardado: (segundosHastaElAviso: Long?) -> Unit = {}
    ) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            guardarPlanUseCase(
                personaNombre = personaNombre,
                restauranteNombre = restauranteNombre,
                ubicacion = ubicacion,
                dia = dia,
                mes = mes,
                anio = anio,
                hora = hora
            )
                .onSuccess { citas ->
                    _state.update {
                        it.copy(isLoading = false, diaSeleccionado = dia, todasLasCitas = citas)
                    }
                    // El aviso se calcula a partir de la fecha de la cita, no
                    // con un retraso fijo: así es un recordatorio de verdad
                    val segundos = calcularAvisoDeCitaUseCase(
                        dia = dia, mes = mes, anio = anio, hora = hora
                    ).getOrNull()

                    onGuardado(segundos)
                }
                .onFailure { excepcion ->
                    _state.update { it.copy(isLoading = false, error = excepcion.message) }
                }
        }
    }

    fun onAction(action: CalendarioAction) {
        when (action) {
            is CalendarioAction.SeleccionarDia ->
                _state.update { it.copy(diaSeleccionado = action.dia) }

            is CalendarioAction.CancelarCita -> viewModelScope.launch {
                cancelarCitaUseCase(action.id)
                    .onSuccess { citas ->
                        _state.update { it.copy(todasLasCitas = citas, error = null) }
                    }
                    .onFailure { excepcion ->
                        _state.update { it.copy(error = excepcion.message) }
                    }
            }

            is CalendarioAction.MesAnterior -> cambiarMes(-1)

            is CalendarioAction.MesSiguiente -> cambiarMes(+1)
        }
    }

    /**
     * Mueve el mes que se está mirando.
     *
     * Se cuenta en meses totales en vez de tratar aparte el salto de diciembre
     * a enero y el de enero a diciembre, que es donde estaban los dos `if` que
     * tenía la pantalla.
     */
    private fun cambiarMes(desplazamiento: Int) {
        _state.update { estado ->
            val total = estado.anioVisualizado * 12 + (estado.mesVisualizado - 1) + desplazamiento
            estado.copy(
                anioVisualizado = total / 12,
                mesVisualizado = total % 12 + 1
            )
        }
    }
}
