package com.pad.dishmatch.features.conocer.presentation

import com.pad.dishmatch.features.miperfil.domain.model.AdjPersonas
import com.pad.dishmatch.features.restaurantes.domain.model.AdjPlato
import com.pad.dishmatch.features.miperfil.domain.model.Perfil

/** Todo lo que el usuario puede hacer en la pantalla de "conocer gente". */
sealed interface ConocerAction {
    data object Pasar : ConocerAction
    data object VolverAVer : ConocerAction
    data class CambiarUsarPerfil(val usar: Boolean) : ConocerAction
    //data class CambiarFiltroDieta(val dieta: AdjPlato?) : ConocerAction
    //data class CambiarFiltroPersonalidad(val personalidad: AdjPersonas?) : ConocerAction
    data class Quedar(val persona: Perfil) : ConocerAction

    data class AlternarFiltroDieta(val dieta: AdjPlato) : ConocerAction
    data class AlternarFiltroPersonalidad(val personalidad: AdjPersonas) : ConocerAction
}
