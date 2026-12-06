package com.pad.dishmatch.features.calendario.domain.usecase

import com.pad.dishmatch.core.fecha.Fechas
import com.pad.dishmatch.features.calendario.domain.model.Cita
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
        mes: Int,
        anio: Int,
        hora: String
    ): Result<List<Cita>> {

        if (personaNombre.isBlank() || restauranteNombre.isBlank()) {
            return Result.failure(IllegalArgumentException("Falta la persona o el local del plan"))
        }
        // instanteDe valida la fecha entera, no solo los rangos: un 31 de
        // febrero o una hora mal escrita devuelven null
        val momentoDeLaCita = Fechas.instanteDe(anio, mes, dia, hora)
            ?: return Result.failure(IllegalArgumentException("Fecha u hora no válidas"))

        // Un plan en el pasado no tiene sentido: no se puede ir, y además nunca
        // llegaría su recordatorio. Se rechaza aquí, en domain, porque es una
        // regla del negocio y no de la pantalla: así vale igual para Android,
        // escritorio y web
        if (momentoDeLaCita <= Fechas.ahora()) {
            return Result.failure(
                IllegalArgumentException("No puedes quedar en una fecha que ya ha pasado")
            )
        }

        // No puede haber dos planes con la misma persona el mismo día y hora
        val yaExiste = repository.getCitas().any {
            it.diaMes == dia && it.mes == mes && it.anio == anio &&
                it.hora == hora && it.personaNombre == personaNombre
        }
        if (yaExiste) {
            return Result.failure(IllegalStateException("Ya tienes ese plan guardado"))
        }

        val cita = Cita(
            id = "plan-$anio-$mes-$dia-$hora-$personaNombre",
            personaNombre = personaNombre,
            restauranteNombre = restauranteNombre,
            ubicacion = ubicacion,
//            fecha = "$dia de ${Fechas.nombreDelMes(mes)}",
            hora = hora,
            diaMes = dia,
            mes = mes,
            anio = anio
        )

        val actualizadas = repository.agregarCita(cita)
            .sortedWith(compareBy({ it.anio }, { it.mes }, { it.diaMes }))
        return Result.success(actualizadas)
    }
}
