package com.pad.dishmatch.features.miperfil.presentation

import com.pad.dishmatch.features.miperfil.domain.model.AdjPersonas
import com.pad.dishmatch.features.restaurantes.domain.model.AdjPlato
import com.pad.dishmatch.features.restaurantes.domain.model.AdjRestaurante

//catálogo de todo lo que el usuario puede hacer en esta pantalla
sealed interface PerfilAction {
    data class CambiarNombre(val nombre: String) : PerfilAction
    data class CambiarBiografia(val biografia: String) : PerfilAction
    data class CambiarFoto(val foto: String?) : PerfilAction
    data class AlternarDieta(val opcion: AdjPlato) : PerfilAction
    data class AlternarPersonalidad(val opcion: AdjPersonas) : PerfilAction
    data class AlternarBusco(val opcion: AdjPersonas) : PerfilAction
    data class AlternarEstilo(val opcion: AdjRestaurante) : PerfilAction
    data object Guardar : PerfilAction
    data object Volver : PerfilAction
    data object CerrarSesion : PerfilAction
}