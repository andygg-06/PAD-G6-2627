package com.pad.dishmatch.features.calendario.domain.usecase

import com.pad.dishmatch.features.calendario.domain.model.Cita
import com.pad.dishmatch.features.calendario.domain.repository.CalendarioRepository

/**
 * Caso de uso: leer las citas del usuario.
 *
 * Las devuelve ordenadas por día, que es como se esperan ver en una agenda.
 * Una lista vacía no es un fallo: es un calendario sin planes todavía.
 */
class ObtenerCitasUseCase(
    private val repository: CalendarioRepository
) {

    suspend operator fun invoke(): Result<List<Cita>> {
        val citas = repository.getCitas().sortedWith(compareBy({ it.anio }, { it.mes }, { it.diaMes }))
        return Result.success(citas)
    }
}
