package com.pad.dishmatch.features.conocer.presentation

import com.pad.dishmatch.features.miperfil.domain.model.AdjPersonas
import com.pad.dishmatch.features.restaurantes.domain.model.AdjPlato
import com.pad.dishmatch.features.miperfil.domain.model.Perfil

/**
 * Todo lo que la pantalla de "conocer gente" necesita para dibujarse.
 *
 * La pantalla no guarda nada por su cuenta: lee de aquí y manda acciones. Así,
 * si se gira el móvil o se vuelve de otra pantalla, no se pierde dónde estaba.
 */
data class ConocerState(
    val cargando: Boolean = false,
    /** Perfil del propio usuario: hace falta para contar gustos en común. */
    val miPerfil: Perfil = Perfil(),
    val candidatos: List<Perfil> = emptyList(),
    val indice: Int = 0,
    val usarPerfil: Boolean = false,
    val filtrosDieta: Set<AdjPlato> = emptySet(),
    val filtrosPersonalidad: Set<AdjPersonas> = emptySet(),
    /** Se rellena cuando la propuesta ya se ha enviado, para poder navegar. */
    val quedadaConfirmada: Perfil? = null,
    val error: String? = null
) {
    /** Persona que se está enseñando ahora mismo, o null si ya no quedan. */
    val actual: Perfil? get() = candidatos.getOrNull(indice)

    /** Cuántos gustos de dieta comparten el usuario y esa persona. */
    fun coincidenciasDeDieta(persona: Perfil): Int =
        persona.dieta.intersect(miPerfil.dieta).size
}
