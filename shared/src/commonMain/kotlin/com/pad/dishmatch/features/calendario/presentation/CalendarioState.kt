package com.pad.dishmatch.features.calendario.presentation

import com.pad.dishmatch.features.calendario.domain.model.Cita

/**
 * Estado de la pantalla del calendario.
 *
 * `citasDelDia` ya no se guarda: se calcula a partir de las otras dos. Antes
 * eran dos listas que había que mantener a la vez, y bastaba olvidarse de una
 * para que la pantalla enseñara datos viejos.
 */
data class CalendarioState(
    val diaSeleccionado: Int = 14,
    val todasLasCitas: List<Cita> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val citasDelDia: List<Cita>
        get() = todasLasCitas.filter { it.diaMes == diaSeleccionado }
}
