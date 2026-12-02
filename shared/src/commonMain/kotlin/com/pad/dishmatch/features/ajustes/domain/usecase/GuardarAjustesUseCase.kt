package com.pad.dishmatch.features.ajustes.domain.usecase

import com.pad.dishmatch.features.ajustes.domain.model.Ajustes
import com.pad.dishmatch.features.ajustes.domain.repository.AjustesRepository

/**
 * Caso de uso: guardar las preferencias que acaba de cambiar el usuario.
 *
 * Aquí viven las reglas de qué valores se aceptan. El radio de búsqueda se
 * limita en vez de rechazarse: viene de un Slider, y si un día alguien cambia
 * el rango del control, la aplicación no debe quedarse sin guardar nada.
 */
class GuardarAjustesUseCase(
    private val repository: AjustesRepository
) {

    suspend operator fun invoke(ajustes: Ajustes): Result<Ajustes> {
        if (ajustes.idioma.isBlank()) {
            return Result.failure(IllegalArgumentException("El idioma no puede estar vacío"))
        }

        val saneados = ajustes.copy(
            radioBusquedaKm = ajustes.radioBusquedaKm.coerceIn(RADIO_MINIMO_KM, RADIO_MAXIMO_KM)
        )

        repository.guardarAjustes(saneados)
        return Result.success(saneados)
    }

    private companion object {
        const val RADIO_MINIMO_KM = 1.0f
        const val RADIO_MAXIMO_KM = 50.0f
    }
}
