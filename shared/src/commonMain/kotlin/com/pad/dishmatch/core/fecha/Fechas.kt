package com.pad.dishmatch.core.fecha

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * El número del mes de una fecha, de 1 (Enero) a 12 (Diciembre).
 *
 * LocalDate.monthNumber está deprecada en kotlinx-datetime 0.7 y el aviso del
 * compilador dice que se use `month`, pero `month` devuelve el enum Month, y
 * la propiedad Month.number que daría el número todavía no existe en esta
 * versión. Hasta que se pueda subir de versión, la cuenta se hace aquí y en un
 * solo sitio: el enum está declarado en orden de calendario, así que Enero
 * tiene ordinal 0.
 */
val LocalDate.numeroDeMes: Int
    get() = month.ordinal + 1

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

    /*private val nombresMeses = listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )*/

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

    /**
     * Instante actual. Hace falta para calcular cuánto queda hasta una cita,
     * donde la fecha sola no basta: también cuenta la hora.
     */
    @OptIn(ExperimentalTime::class)
    fun ahora(): Instant = Clock.System.now()

    /** Nombre del mes en castellano, de 1 (Enero) a 12 (Diciembre). */
    /*fun nombreDelMes(mes: Int): String =
        nombresMeses.getOrElse(mes - 1) { "" }*/

    /**
     * El instante exacto de una cita, a partir de su fecha y de la hora tal
     * como se guarda ("21:00"). Devuelve null si los datos no forman una fecha
     * real: un 31 de febrero, o una hora mal escrita.
     *
     * Está aquí y no en un caso de uso porque lo necesitan dos: el que guarda
     * el plan, para no dejar guardar uno en el pasado, y el que calcula el
     * aviso. Con dos copias, cualquier cambio en el formato rompería una.
     */
    @OptIn(ExperimentalTime::class)
    fun instanteDe(anio: Int, mes: Int, dia: Int, hora: String): Instant? {
        val partes = hora.split(":")
        if (partes.size != 2) return null

        val horas = partes[0].trim().toIntOrNull() ?: return null
        val minutos = partes[1].trim().toIntOrNull() ?: return null
        if (horas !in 0..23 || minutos !in 0..59) return null

        return try {
            LocalDateTime(anio, mes, dia, horas, minutos)
                .toInstant(TimeZone.currentSystemDefault())
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}
