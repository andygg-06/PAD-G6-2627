package com.pad.dishmatch.features.calendario.data.repository

import com.pad.dishmatch.core.fecha.Fechas
import com.pad.dishmatch.core.fecha.numeroDeMes
import com.pad.dishmatch.features.calendario.domain.model.Cita
import com.pad.dishmatch.features.calendario.domain.repository.CalendarioRepository
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/**
 * Implementación del repositorio del calendario.
 *
 * Las citas viven en memoria mientras la aplicación está abierta. Antes la
 * lista estaba en un `companion object` para que todas las instancias del
 * repositorio vieran las mismas citas; con el contenedor de dependencias ya no
 * hace falta, porque solo existe una instancia en toda la aplicación.
 *
 * Las citas de ejemplo se construyen a partir del día de hoy y no con fechas
 * escritas a mano: así no envejecen y siempre caen en los próximos días, que
 * es lo que tiene sentido ver al abrir una agenda.
 */
class CalendarioRepositoryImpl : CalendarioRepository {

    private val citas = mutableListOf<Cita>().apply {
        add(citaDeEjemplo(3, "Carlos V.", "El Bistro de Pedro", "Madrid - Centro", "20:30"))
        add(citaDeEjemplo(10, "Ana R.", "Taberna La Chulapa", "Madrid - Centro", "21:00"))
        add(citaDeEjemplo(17, "Elena M.", "Wok & Roll", "Madrid - Malasaña", "14:30"))
    }

    override suspend fun getCitas(): List<Cita> = citas.toList()

    override suspend fun cancelarCita(id: String): List<Cita> {
        citas.removeAll { it.id == id }
        return citas.toList()
    }

    override suspend fun agregarCita(cita: Cita): List<Cita> {
        citas.add(cita)
        return citas.toList()
    }

    /** Una cita de ejemplo dentro de [dentroDeDias] días a partir de hoy. */
    private fun citaDeEjemplo(
        dentroDeDias: Int,
        persona: String,
        restaurante: String,
        ubicacion: String,
        hora: String
    ): Cita {
        val fecha: LocalDate = Fechas.hoy().plus(DatePeriod(days = dentroDeDias))
        return Cita(
            id = "ejemplo-$dentroDeDias-$persona",
            personaNombre = persona,
            restauranteNombre = restaurante,
            ubicacion = ubicacion,
//            fecha = "${fecha.day} de ${Fechas.nombreDelMes(fecha.numeroDeMes)}",
            hora = hora,
            diaMes = fecha.day,
            mes = fecha.numeroDeMes,
            anio = fecha.year
        )
    }
}
