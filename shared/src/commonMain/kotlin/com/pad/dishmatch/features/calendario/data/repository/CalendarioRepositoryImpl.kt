package com.pad.dishmatch.features.calendario.data.repository

import com.pad.dishmatch.features.calendario.domain.Cita
import com.pad.dishmatch.features.calendario.domain.repository.CalendarioRepository

/**
 * Implementación del repositorio del calendario.
 *
 * Las citas viven en memoria mientras la aplicación está abierta. Antes la
 * lista estaba en un `companion object` para que todas las instancias del
 * repositorio vieran las mismas citas; con el contenedor de dependencias ya no
 * hace falta, porque solo existe una instancia en toda la aplicación.
 */
class CalendarioRepositoryImpl : CalendarioRepository {

    private val citas = mutableListOf(
        Cita(
            id = "1",
            personaNombre = "Carlos V.",
            restauranteNombre = "El Bistro de Pedro",
            ubicacion = "Madrid - Centro",
            fecha = "14 de Noviembre",
            hora = "20:30",
            diaMes = 14
        ),
        Cita(
            id = "2",
            personaNombre = "Ana R.",
            restauranteNombre = "Taberna La Chulapa",
            ubicacion = "Madrid - Centro",
            fecha = "21 de Noviembre",
            hora = "21:00",
            diaMes = 21
        ),
        Cita(
            id = "3",
            personaNombre = "Elena M.",
            restauranteNombre = "Wok & Roll",
            ubicacion = "Madrid - Malasaña",
            fecha = "28 de Noviembre",
            hora = "14:30",
            diaMes = 28
        )
    )

    override suspend fun getCitas(): List<Cita> = citas.toList()

    override suspend fun cancelarCita(id: String): List<Cita> {
        citas.removeAll { it.id == id }
        return citas.toList()
    }

    override suspend fun agregarCita(cita: Cita): List<Cita> {
        citas.add(cita)
        return citas.toList()
    }
}
