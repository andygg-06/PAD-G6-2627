package com.pad.dishmatch.features.conocer.domain.repository

import com.pad.dishmatch.features.miperfil.domain.model.Perfil

/**
 * Interfaz del repositorio de "conocer gente".
 *
 * Vive en domain y no sabe de dónde salen los datos: hoy son una lista de
 * ejemplo dentro de la aplicación y mañana podrían venir de un servidor, sin
 * que cambie nada de lo que hay por encima. Los métodos son `suspend` porque
 * en cuanto detrás haya una consulta real no debe bloquearse la interfaz.
 */
interface ConocerRepository {

    /** Personas disponibles para quedar. */
    suspend fun obtenerCandidatos(): List<Perfil>

    /** Envía una propuesta de quedada y devuelve si se ha podido registrar. */
    suspend fun proponerQuedada(personaId: String): Boolean
}
