package com.pad.dishmatch.features.miperfil.presentation

import com.pad.dishmatch.features.miperfil.domain.model.Perfil

//todo lo que cambia en la pantalla en un solo objeto
//no se modifica, siempre se crea uno nuevo con .copy
data class PerfilState(
    val perfil: Perfil = Perfil()
)