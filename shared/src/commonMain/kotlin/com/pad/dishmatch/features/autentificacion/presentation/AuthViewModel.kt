package com.pad.dishmatch.features.autentificacion.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pad.dishmatch.features.autentificacion.domain.usecase.ActualizarPerfilUseCase
import com.pad.dishmatch.features.autentificacion.domain.usecase.CerrarSesionUseCase
import com.pad.dishmatch.features.autentificacion.domain.usecase.IniciarSesionUseCase
import com.pad.dishmatch.features.autentificacion.domain.usecase.ObtenerCuentaActualUseCase
import com.pad.dishmatch.features.autentificacion.domain.usecase.RegistrarUseCase
import com.pad.dishmatch.features.miperfil.domain.model.Perfil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de la autenticación.
 *
 * La feature no tenía ninguno: App.kt se construía un AuthRepositoryImpl y lo
 * llamaba directamente desde las lambdas de las pantallas, que devolvían el
 * mensaje de error de vuelta. Eso solo funcionaba porque el repositorio era
 * síncrono; ahora que escribe en disco fuera del hilo principal, el error
 * tiene que viajar por el estado.
 */
class AuthViewModel(
    private val iniciarSesionUseCase: IniciarSesionUseCase,
    private val registrarUseCase: RegistrarUseCase,
    private val cerrarSesionUseCase: CerrarSesionUseCase,
    private val obtenerCuentaActualUseCase: ObtenerCuentaActualUseCase,
    private val actualizarPerfilUseCase: ActualizarPerfilUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    /** El perfil de quien ha entrado, o uno vacío si todavía no hay nadie. */
    val perfil: Perfil
        get() = _state.value.cuenta?.perfil ?: Perfil()

    init {
        comprobarSesion()
    }

    private fun comprobarSesion() {
        viewModelScope.launch {
            obtenerCuentaActualUseCase()
                .onSuccess { cuenta ->
                    _state.update { it.copy(cuenta = cuenta, comprobandoSesion = false) }
                }
                .onFailure {
                    _state.update { it.copy(comprobandoSesion = false) }
                }
        }
    }

    fun onAction(action: AuthAction) {
        when (action) {
            is AuthAction.IniciarSesion -> iniciarSesion(action.email, action.password)

            is AuthAction.Registrar ->
                registrar(action.nombre, action.email, action.password, action.consentimientoSalud)

            is AuthAction.GuardarPerfil -> guardarPerfil(action.perfil)

            is AuthAction.CerrarSesion -> cerrarSesion()

            is AuthAction.LimpiarError -> _state.update { it.copy(error = null) }
        }
    }

    private fun iniciarSesion(email: String, password: String) {
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }

            iniciarSesionUseCase(email, password)
                .onSuccess { cuenta ->
                    _state.update { it.copy(cargando = false, cuenta = cuenta) }
                }
                .onFailure { excepcion ->
                    _state.update { it.copy(cargando = false, error = excepcion.message) }
                }
        }
    }

    private fun registrar(
        nombre: String,
        email: String,
        password: String,
        consentimientoSalud: Boolean
    ) {
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }

            registrarUseCase(
                email = email,
                password = password,
                perfil = Perfil(nombre = nombre),
                consentimientoSalud = consentimientoSalud
            )
                .onSuccess { cuenta ->
                    _state.update { it.copy(cargando = false, cuenta = cuenta) }
                }
                .onFailure { excepcion ->
                    _state.update { it.copy(cargando = false, error = excepcion.message) }
                }
        }
    }

    private fun guardarPerfil(perfil: Perfil) {
        viewModelScope.launch {
            actualizarPerfilUseCase(perfil)
                .onSuccess { cuenta ->
                    _state.update { it.copy(cuenta = cuenta, error = null) }
                }
                .onFailure { excepcion ->
                    _state.update { it.copy(error = excepcion.message) }
                }
        }
    }

    private fun cerrarSesion() {
        viewModelScope.launch {
            cerrarSesionUseCase()
                .onSuccess {
                    _state.update { AuthState(comprobandoSesion = false) }
                }
                .onFailure { excepcion ->
                    _state.update { it.copy(error = excepcion.message) }
                }
        }
    }
}
