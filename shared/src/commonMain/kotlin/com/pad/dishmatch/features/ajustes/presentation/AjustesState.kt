package com.pad.dishmatch.features.ajustes.presentation

import com.pad.dishmatch.features.ajustes.domain.model.Ajustes

/**
 * Lo que la pantalla de ajustes necesita para dibujarse.
 *
 * Sustituye a `guardadoExitoso`, que estaba declarado pero no lo leía nadie,
 * por `error`, que sí se usa: es donde acaba el mensaje cuando un caso de uso
 * rechaza un cambio.
 */
data class AjustesState(
    val ajustes: Ajustes = Ajustes(),
    val error: String? = null
)
