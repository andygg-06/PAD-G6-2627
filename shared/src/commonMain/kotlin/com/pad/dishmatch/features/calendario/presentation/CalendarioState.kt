package com.pad.dishmatch.features.calendario.presentation

import com.pad.dishmatch.core.fecha.Fechas
import com.pad.dishmatch.core.fecha.numeroDeMes
import com.pad.dishmatch.features.calendario.domain.model.Cita

/**
 * Estado de la pantalla del calendario.
 *
 * El día seleccionado arranca en hoy. Antes era un 14 escrito a mano, resto de
 * cuando el calendario tenía la fecha fija: al ir a quedar con alguien salía
 * siempre marcado el día 14, estuviéramos en el mes que estuviéramos.
 *
 * El mes y el año que se están mirando viven aquí y ya no dentro de la
 * pantalla. Son cosas que el usuario cambia con las flechas, y el estado es
 * donde tiene que estar lo que cambia a la vista. Además hacen falta aquí para
 * que `citasDelDia` pueda filtrar bien.
 *
 * `citasDelDia` no se guarda, se calcula: antes eran dos listas que había que
 * mantener a la vez, y bastaba olvidarse de una para enseñar datos viejos.
 */
data class CalendarioState(
    val diaSeleccionado: Int = Fechas.hoy().day,
    val mesVisualizado: Int = Fechas.hoy().numeroDeMes,
    val anioVisualizado: Int = Fechas.hoy().year,
    val todasLasCitas: List<Cita> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
) {
    /**
     * Las citas del día elegido.
     *
     * Compara también mes y año. Antes solo miraba el número del día, así que
     * un plan del 5 de enero salía al abrir el 5 de diciembre.
     */
    val citasDelDia: List<Cita>
        get() = todasLasCitas.filter {
            it.diaMes == diaSeleccionado &&
                it.mes == mesVisualizado &&
                it.anio == anioVisualizado
        }
}
