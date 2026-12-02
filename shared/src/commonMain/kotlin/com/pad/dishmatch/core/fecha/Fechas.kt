package com.pad.dishmatch.core.fecha

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * Utilidades de fecha compartidas por toda la aplicación.
 *
 * Vive en `core` y no en una feature concreta porque no es de nadie: la
 * necesitan el calendario para saber en qué día estamos y el caso de uso que
 * guarda los planes para escribir la fecha de la cita. Es justo lo que la capa
 * `core` debe contener: herramientas técnicas transversales, sin reglas de
 * negocio dentro.
 */
object Fechas {

    private val nombresMeses = listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )

    /**
     * Fecha de hoy según el reloj y la zona horaria del dispositivo.
     *
     * Se usa kotlinx-datetime porque en el módulo compartido no hay forma de
     * preguntar la fecha: `commonMain` no conoce ni java.time ni el Date de
     * JavaScript, y esta biblioteca resuelve las cuatro plataformas a la vez.
     */
    @OptIn(ExperimentalTime::class)
    fun hoy(): LocalDate =
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

    /** Nombre del mes en castellano, de 1 (Enero) a 12 (Diciembre). */
    fun nombreDelMes(mes: Int): String =
        nombresMeses.getOrElse(mes - 1) { "" }
}
