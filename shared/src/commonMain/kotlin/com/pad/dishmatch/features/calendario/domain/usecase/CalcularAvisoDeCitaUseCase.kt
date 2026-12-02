package com.pad.dishmatch.features.calendario.domain.usecase

import com.pad.dishmatch.core.fecha.Fechas
import kotlin.time.Duration.Companion.minutes

/**
 * Caso de uso: cuánto falta para avisar de una cita.
 *
 * Devuelve los segundos que hay que esperar antes de lanzar el recordatorio.
 * La regla vive aquí y no en la capa de Android: cuándo se avisa es una
 * decisión del producto, y quien lanza la notificación solo necesita saber
 * cuántos segundos esperar.
 *
 * No es `suspend` porque no pide datos a nadie: solo hace cuentas con el reloj.
 * Mismo criterio que RecomendarPlatoUseCase.
 */
class CalcularAvisoDeCitaUseCase {

    operator fun invoke(
        dia: Int,
        mes: Int,
        anio: Int,
        hora: String
    ): Result<Long> {

        val momentoDeLaCita = Fechas.instanteDe(anio, mes, dia, hora)
            ?: return Result.failure(IllegalArgumentException("Fecha u hora no válidas"))

        val ahora = Fechas.ahora()

        if (momentoDeLaCita <= ahora) {
            return Result.failure(IllegalStateException("Esa cita ya ha pasado"))
        }

        val momentoDelAviso = momentoDeLaCita - ANTELACION

        // Si la cita es dentro de menos de media hora todavía queremos avisar,
        // pero no en el pasado: en ese caso se avisa casi enseguida
        val espera = (momentoDelAviso - ahora).inWholeSeconds
        return Result.success(if (espera < MINIMO_SEGUNDOS) MINIMO_SEGUNDOS else espera)
    }

    private companion object {
        /**
         * Cuánto antes de la cita se avisa.
         *
         * Media hora: las citas son a la hora de comer o de cenar, y con más
         * antelación el aviso llega cuando el usuario todavía está a otra cosa.
         */
        val ANTELACION = 30.minutes

        /**
         * Espera mínima. Si la cita es inminente el aviso saldría en el pasado,
         * así que se lanza unos segundos después en lugar de perderse.
         */
        const val MINIMO_SEGUNDOS = 10L
    }
}
