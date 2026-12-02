package com.pad.dishmatch

import PerfilScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pad.dishmatch.di.AppContainer
import com.pad.dishmatch.di.DefaultAppContainer
import com.pad.dishmatch.features.ajustes.presentation.AjustesViewModel
import com.pad.dishmatch.features.ajustes.ui.AjustesScreenRoot
import com.pad.dishmatch.features.autentificacion.data.AuthRepositoryImpl
import com.pad.dishmatch.features.autentificacion.domain.ResultadoAuth
import com.pad.dishmatch.features.autentificacion.presentation.LoginScreen
import com.pad.dishmatch.features.autentificacion.presentation.RegistroScreen
import com.pad.dishmatch.features.calendario.ui.CalendarioScreenRoot
import com.pad.dishmatch.features.calendario.presentation.CalendarioViewModel
import com.pad.dishmatch.features.conocer.presentation.ConocerViewModel
import com.pad.dishmatch.features.conocer.ui.ConocerScreenRoot
import com.pad.dishmatch.features.mapa.presentation.MapaViewModel
import com.pad.dishmatch.features.mapa.ui.MapaScreenRoot
import com.pad.dishmatch.features.miperfil.data.PerfilRepositoryImpl
import com.pad.dishmatch.features.restaurantes.ui.CrearRestauranteScreen
import com.pad.dishmatch.features.restaurantes.presentation.RecomendacionPlatoViewModel
import com.pad.dishmatch.features.restaurantes.presentation.RestaurantesViewModel
import com.pad.dishmatch.features.restaurantes.ui.RecomendacionPlatoScreenRoot
import com.pad.dishmatch.features.restaurantes.ui.RestaurantesScreenRoot
import com.pad.dishmatch.model.Perfil
import com.pad.dishmatch.model.Restaurante

import com.pad.dishmatch.ui.home.PaginaPrincipal
import com.pad.dishmatch.ui.theme.TemaDishMatch

/** Sin espera: la confirmación tiene que salir en cuanto se guarda el plan. */
private const val SIN_RETRASO = 0L

/**
 * @param appContainer contenedor de dependencias. Viene con un valor por
 *   defecto para que escritorio y web no tengan que construirlo; en Android lo
 *   pasa MainActivity, que es la dueña del ciclo de vida.
 */
@Composable
@Preview
fun App(
    appContainer: AppContainer = DefaultAppContainer(),
    toScreen: String? = null,
    onProgramarRecordatorio: (titulo: String, mensaje: String, delaySegundos: Long) -> Unit = { _, _, _ -> },
    onPantallaAbierta: () -> Unit = {}
) {
    val ajustesViewModel = remember {
        AjustesViewModel(
            obtenerAjustesUseCase = appContainer.obtenerAjustesUseCase,
            guardarAjustesUseCase = appContainer.guardarAjustesUseCase,
            restablecerAjustesUseCase = appContainer.restablecerAjustesUseCase
        )
    }
    val ajustesState by ajustesViewModel.state.collectAsStateWithLifecycle()

    TemaDishMatch(oscuro = ajustesState.ajustes.temaOscuro) {
        Surface(modifier = Modifier.fillMaxSize()) {

            val auth = remember { AuthRepositoryImpl() }
            var cuenta by remember { mutableStateOf(auth.cuentaActual()) }

            // Pila de navegacion (Backstack LIFO)
            val pilaNavegacion = remember {
                mutableStateListOf(if (cuenta == null) "login" else (toScreen ?: "principal"))
            }
            val pantallaActual = pilaNavegacion.lastOrNull() ?: "principal"

            fun navegarA(pantalla: String) {
                pilaNavegacion.add(pantalla)
            }

            fun volverAtras() {
                if (pilaNavegacion.size > 1) {
                    pilaNavegacion.removeAt(pilaNavegacion.lastIndex)
                }
            }

            fun reiniciarA(pantalla: String) {
                pilaNavegacion.clear()
                pilaNavegacion.add(pantalla)
            }

            LaunchedEffect(toScreen) {
                if (cuenta != null) toScreen?.let {
                    navegarA(it)
                    onPantallaAbierta()
                }
            }

            var perfil by remember { mutableStateOf(cuenta?.perfil ?: Perfil()) }

            val calendarioViewModel = remember {
                CalendarioViewModel(
                    obtenerCitasUseCase = appContainer.obtenerCitasUseCase,
                    guardarPlanUseCase = appContainer.guardarPlanUseCase,
                    cancelarCitaUseCase = appContainer.cancelarCitaUseCase,
                    calcularAvisoDeCitaUseCase = appContainer.calcularAvisoDeCitaUseCase
                )
            }
            val calendarioState by calendarioViewModel.state.collectAsStateWithLifecycle()
            val mapaViewModel = remember {
                MapaViewModel(
                    filtrarPuntosPorDistanciaUseCase = appContainer.filtrarPuntosPorDistanciaUseCase
                )
            }

            // El ViewModel recibe casos de uso del contenedor: desde aquí ya no
            // se crea ningún repositorio a mano
            val conocerViewModel = remember {
                ConocerViewModel(
                    obtenerCandidatosUseCase = appContainer.obtenerCandidatosUseCase,
                    proponerQuedadaUseCase = appContainer.proponerQuedadaUseCase
                )
            }

            val restaurantesViewModel = remember {
                RestaurantesViewModel(
                    obtenerRestaurantesUseCase = appContainer.obtenerRestaurantesUseCase,
                    agregarRestauranteUseCase = appContainer.agregarRestauranteUseCase
                )
            }

            val recomendacionViewModel = remember {
                RecomendacionPlatoViewModel(
                    recomendarPlatoUseCase = appContainer.recomendarPlatoUseCase
                )
            }

            val perfilRepo = remember { PerfilRepositoryImpl(auth) }
            var personaElegida by remember { mutableStateOf<Perfil?>(null) }
            var restauranteElegido by remember { mutableStateOf<Restaurante?>(null) }
            var planPendiente by remember { mutableStateOf<Pair<Perfil, Restaurante>?>(null) }

            when (pantallaActual) {
                "login" -> LoginScreen(
                    onLogin = { email, pass ->
                        when (val r = auth.iniciarSesion(email, pass)) {
                            is ResultadoAuth.Exito -> {
                                cuenta = r.cuenta
                                perfil = r.cuenta.perfil
                                reiniciarA("principal")
                                null
                            }
                            is ResultadoAuth.Fallo -> r.mensaje
                        }
                    },
                    onIrRegistro = { navegarA("registro") }
                )

                "registro" -> RegistroScreen(
                    onRegistrar = { nombre, email, pass, consentimientoSalud ->
                        when (val r = auth.registrar(email, pass, Perfil(nombre = nombre), consentimientoSalud)) {
                            is ResultadoAuth.Exito -> {
                                cuenta = r.cuenta
                                perfil = r.cuenta.perfil
                                reiniciarA("perfil")
                                null
                            }
                            is ResultadoAuth.Fallo -> r.mensaje
                        }
                    },
                    onVolverLogin = { volverAtras() }
                )

                "principal" -> PaginaPrincipal(
                    proximaCita = calendarioState.todasLasCitas.firstOrNull(),
                    onIrCalendario = { navegarA("calendario") },
                    onIrMapa = { navegarA("mapa") },
                    onIrAjustes = { navegarA("ajustes") },
                    onIrPerfil = { navegarA("perfil") },
                    onIrConocer = { personaElegida = null; restauranteElegido = null; navegarA("conocer") },
                    onIrRestaurante = { personaElegida = null; restauranteElegido = null; navegarA("restaurante") }
                )

                "calendario" -> CalendarioScreenRoot(
                    viewModel = calendarioViewModel,
                    onVolverClick = {
                        planPendiente = null
                        volverAtras()
                    },
                    textoPlanPendiente = planPendiente?.let { (p, r) ->
                        "Tu plan con ${p.nombre} en ${r.nom}"
                    },
                    onGuardarPlan = { dia, mes, anio, horaElegida ->
                        val plan = planPendiente
                        if (plan != null) {
                            calendarioViewModel.guardarPlan(
                                personaNombre = plan.first.nombre,
                                restauranteNombre = plan.second.nom,
                                ubicacion = plan.second.ubicacion,
                                dia = dia,
                                mes = mes,
                                anio = anio,
                                hora = horaElegida,
                                // Solo si la cita se ha guardado de verdad: así no
                                // se programa un aviso de un plan que no existe
                                onGuardado = { segundosHastaElAviso ->
                                    // Solo si el usuario quiere avisos de citas
                                    if (ajustesState.ajustes.avisosCitas) {

                                        // Dos avisos con dos propósitos: la
                                        // confirmación sale enseguida y dice que
                                        // el plan ha quedado guardado
                                        onProgramarRecordatorio(
                                            "Plan confirmado",
                                            "Has quedado con ${plan.first.nombre} en ${plan.second.nom} " +
                                                "el día $dia a las $horaElegida",
                                            SIN_RETRASO
                                        )

                                        // Y el recordatorio, que llega media hora
                                        // antes. Llega null si la cita no admite
                                        // aviso: entonces solo va la confirmación
                                        if (segundosHastaElAviso != null) {
                                            onProgramarRecordatorio(
                                                "Tienes plan dentro de media hora",
                                                "${plan.first.nombre} te espera en ${plan.second.nom} " +
                                                    "a las $horaElegida",
                                                segundosHastaElAviso
                                            )
                                        }
                                    }
                                    planPendiente = null
                                    personaElegida = null
                                    restauranteElegido = null
                                    reiniciarA("principal")
                                }
                            )
                        }
                    }
                )

                "mapa" -> MapaScreenRoot(
                    viewModel = mapaViewModel,
                    onVolverClick = { volverAtras() }
                )

                "ajustes" -> AjustesScreenRoot(
                    viewModel = ajustesViewModel,
                    onVolverClick = { volverAtras() }
                )

                "perfil" -> PerfilScreen(
                    perfil = perfil,
                    onGuardar = { perfil = it; perfilRepo.guardarPerfil(it) },
                    onVolverClick = { volverAtras() },
                    onCerrarSesion = {
                        auth.cerrarSesion()
                        cuenta = null
                        perfil = Perfil()
                        personaElegida = null
                        restauranteElegido = null
                        planPendiente = null
                        reiniciarA("login")
                    }
                )

                "restaurante" -> RestaurantesScreenRoot(
                    viewModel = restaurantesViewModel,
                    miPerfil = perfil,
                    persona = personaElegida,
                    onVolverClick = {
                        personaElegida = null
                        volverAtras()
                    },
                    onCrearRestauranteClick = { navegarA("crear_restaurante") },
                    onElegir = { r, luegoPersona ->
                        restauranteElegido = r
                        val p = personaElegida
                        if (p != null) {
                            navegarA("recomendacion")
                        } else if (luegoPersona) {
                            navegarA("conocer")
                        } else {
                            navegarA("recomendacion")
                        }
                    }
                )

                "crear_restaurante" -> CrearRestauranteScreen(
                    onVolverClick = { volverAtras() },
                    onGuardarRestaurante = { nuevo ->
                        // El alta pasa por el ViewModel: App ya no toca datos
                        restaurantesViewModel.agregarRestaurante(nuevo)
                        volverAtras()
                    }
                )

                "conocer" -> ConocerScreenRoot(
                    viewModel = conocerViewModel,
                    miPerfil = perfil,
                    restaurante = restauranteElegido,
                    onVolverClick = {
                        restauranteElegido = null
                        volverAtras()
                    },
                    onQuedar = { p ->
                        personaElegida = p
                        val r = restauranteElegido
                        if (r != null) {
                            navegarA("recomendacion")
                        } else {
                            navegarA("restaurante")
                        }
                    }
                )

                "recomendacion" -> RecomendacionPlatoScreenRoot(
                    viewModel = recomendacionViewModel,
                    miPerfil = perfil,
                    persona = personaElegida,
                    restaurante = restauranteElegido,
                    onVolverClick = {
                        volverAtras()
                    },
                    onConfirmarPlan = {
                        val p = personaElegida
                        val r = restauranteElegido
                        if (p != null && r != null) {
                            planPendiente = p to r
                            navegarA("calendario")
                        } else {
                            reiniciarA("principal")
                        }
                    }
                )
            }
        }
    }
}
