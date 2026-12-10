package com.pad.dishmatch.features.miperfil.presentation

import androidx.lifecycle.ViewModel
import com.pad.dishmatch.features.miperfil.domain.model.Perfil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class PerfilViewModel(
    perfilInicial: Perfil,
    //quien crea el ViewModel decide cómo se guarda
    private val guardarPerfil: (Perfil) -> Unit
) : ViewModel() {

    private val _state = MutableStateFlow(PerfilState(perfilInicial))
    val state = _state.asStateFlow()

//acciones del usuario
fun onAction(action: PerfilAction) {
        when (action) {
            is PerfilAction.CambiarNombre -> editar { it.copy(nombre = action.nombre) }
            is PerfilAction.CambiarBiografia -> editar { it.copy(biografia = action.biografia) }
            is PerfilAction.CambiarFoto -> editar { it.copy(foto = action.foto) }
            is PerfilAction.AlternarDieta -> editar { it.copy(dieta = it.dieta.alternar(action.opcion)) }
            is PerfilAction.AlternarPersonalidad -> editar { it.copy(personalidad = it.personalidad.alternar(action.opcion)) }
            is PerfilAction.AlternarBusco -> editar { it.copy(busco = it.busco.alternar(action.opcion)) }
            is PerfilAction.AlternarEstilo -> editar { it.copy(estilosRestaurante = it.estilosRestaurante.alternar(action.opcion)) }
            is PerfilAction.Guardar -> guardarPerfil(_state.value.perfil)
            //la navegación la gestiona PerfilScreenRoot
            is PerfilAction.Volver, is PerfilAction.CerrarSesion -> {}
        }
    }

    //crea un State nuevo con el perfil modificado
    private fun editar(cambio: (Perfil) -> Perfil) {
        _state.update { it.copy(perfil = cambio(it.perfil)) }
    }

    //si la opción está, la quita. si no, la añade
    private fun <T> Set<T>.alternar(opcion: T): Set<T> =
        if (opcion in this) this - opcion else this + opcion
}