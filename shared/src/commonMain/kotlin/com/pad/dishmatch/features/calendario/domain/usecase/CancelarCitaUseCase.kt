package com.pad.dishmatch.features.calendario.domain.usecase

import com.pad.dishmatch.features.calendario.domain.model.Cita
import com.pad.dishmatch.features.calendario.domain.repository.CalendarioRepository

/**
 * Caso de uso: cancelar una cita.
 *
 * Devuelve la lista ya sin ella, para que la pantalla se actualice de una vez
 * en lugar de borrar y volver a preguntar.
 */
class CancelarCitaUseCase(
    private val repository: CalendarioRepository
) {

    suspend operator fun invoke(id: String): Result<List<Cita>> {
        if (id.isBlank()) {
            return Result.failure(IllegalArgumentException("Cita no válida"))
        }

        val restantes = repository.cancelarCita(id).sortedWith(compareBy({ it.anio }, { it.mes }, { it.diaMes }))
        return Result.success(restantes)
    }
}
