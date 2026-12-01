package com.pad.dishmatch.features.calendario.domain.usecase

import com.pad.dishmatch.features.calendario.domain.Cita
import com.pad.dishmatch.features.calendario.domain.repository.CalendarioRepository

/**
 * Caso de uso: convertir en cita el plan que el usuario acaba de confirmar.
 *
 * Es aquí donde se decide cómo se construye una cita: el identificador, el
 * texto de la fecha y el estado inicial. Antes eso estaba dentro del
 * ViewModel, que no es su sitio: son reglas del negocio, no de la pantalla.
 */
class GuardarPlanUseCase(
    private val repository: CalendarioRepository
) {

    suspend operator fun invoke(
        personaNombre: String,
        restauranteNombre: String,
        ubicacion: String,
        dia: Int,
        hora: String
    ): Result<List<Cita>> {

        if (personaNombre.isBlank() || restauranteNombre.isBlank()) {
            return Result.failure(IllegalArgumentException("Falta la persona o el local del plan"))
        }
        if (dia !in 1..31) {
            return Result.failure(IllegalArgumentException("Día no válido"))
        }

        // No puede haber dos planes con la misma persona el mismo día y hora
        val yaExiste = repository.getCitas().any {
            it.diaMes == dia && it.hora == hora && it.personaNombre == personaNombre
        }
        if (yaExiste) {
            return Result.failure(IllegalStateException("Ya tienes ese plan guardado"))
        }

        val cita = Cita(
            id = "plan-$dia-$hora-$personaNombre",
            personaNombre = personaNombre,
            restauranteNombre = restauranteNombre,
            ubicacion = ubicacion,
            fecha = "$dia de Noviembre",
            hora = hora,
            diaMes = dia
        )

        val actualizadas = repository.agregarCita(cita).sortedBy { it.diaMes }
        return Result.success(actualizadas)
    }
}
