package com.pad.dishmatch.features.calendario.domain.repository

import com.pad.dishmatch.features.calendario.domain.model.Cita

/**
 * Interfaz del repositorio del calendario.
 *
 * Cada método devuelve la lista completa ya actualizada, para que quien llame
 * no tenga que volver a preguntar después de cambiar algo.
 */
interface CalendarioRepository {

    /** Todas las citas guardadas. */
    suspend fun getCitas(): List<Cita>

    /** Borra una cita y devuelve cómo queda la lista. */
    suspend fun cancelarCita(id: String): List<Cita>

    /** Guarda una cita nueva y devuelve cómo queda la lista. */
    suspend fun agregarCita(cita: Cita): List<Cita>
}
