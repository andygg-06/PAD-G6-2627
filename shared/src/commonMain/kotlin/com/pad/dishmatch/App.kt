package com.pad.dishmatch

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pad.dishmatch.core.ui.language.LocalAppLocale
import com.pad.dishmatch.core.ui.theme.TemaDishMatch
import com.pad.dishmatch.di.AppContainer
import com.pad.dishmatch.di.DefaultAppContainer
import com.pad.dishmatch.features.ajustes.domain.model.Idiomas
import com.pad.dishmatch.features.ajustes.presentation.AjustesViewModel
import com.pad.dishmatch.features.ajustes.ui.AjustesScreenRoot
import com.pad.dishmatch.features.autentificacion.presentation.AuthAction
import com.pad.dishmatch.features.autentificacion.presentation.AuthViewModel
import com.pad.dishmatch.features.autentificacion.ui.LoginScreen
import com.pad.dishmatch.features.autentificacion.ui.RegistroScreen
import com.pad.dishmatch.features.calendario.presentation.CalendarioViewModel
import com.pad.dishmatch.features.calendario.ui.CalendarioScreenRoot
import com.pad.dishmatch.features.conocer.presentation.ConocerViewModel
import com.pad.dishmatch.features.conocer.ui.ConocerScreenRoot
import com.pad.dishmatch.features.home.presentation.PaginaPrincipal
import com.pad.dishmatch.features.mapa.presentation.MapaViewModel
import com.pad.dishmatch.features.mapa.ui.MapaScreenRoot
import com.pad.dishmatch.features.miperfil.domain.model.Perfil
import com.pad.dishmatch.features.miperfil.presentation.PerfilViewModel
import com.pad.dishmatch.features.miperfil.ui.PerfilScreenRoot
import com.pad.dishmatch.features.restaurantes.domain.model.Restaurante
import com.pad.dishmatch.features.restaurantes.presentation.RecomendacionPlatoViewModel
import com.pad.dishmatch.features.restaurantes.presentation.RestaurantesViewModel
import com.pad.dishmatch.features.restaurantes.ui.CrearRestauranteScreen
import com.pad.dishmatch.features.restaurantes.ui.RecomendacionPlatoScreenRoot
import com.pad.dishmatch.features.restaurantes.ui.RestaurantesScreenRoot
import dishmatch.shared.generated.resources.Res
import dishmatch.shared.generated.resources.app_plan_pendiente
import dishmatch.shared.generated.resources.notif_confirmacion_titulo
import dishmatch.shared.generated.resources.notif_plan_mensaje
import dishmatch.shared.generated.resources.notif_recordatorio_mensaje
import dishmatch.shared.generated.resources.notif_recordatorio_titulo
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

/*la confirmación tiene que salir en cuanto se guarda el plan. */
private const val SIN_RETRASO = 0L

/**
 * @param appContainer contenedor de dependencias. Viene con un valor por
 *   defecto para que escritorio y web no tengan que construirlo; en Android lo
 *   pasa MainActivity, que es la dueña del ciclo de vida.
 */

@Composable
private fun ConIdioma(idioma: Any, contenido: @Composable () -> Unit) {
    key(idioma) { contenido() }
}
@Composable
@Preview
fun App(
    appContainer: AppContainer = DefaultAppContainer(),
    toScreen: String? = null,
    onProgramarRecordatorio: (titulo: String, mensaje: String, delaySegundos: Long) -> Unit = { _, _, _ -> },
    onPantallaAbierta: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val ajustesViewModel = remember {
        AjustesViewModel(
            obtenerAjustesUseCase = appContainer.obtenerAjustesUseCase,
            guardarAjustesUseCase = appContainer.guardarAjustesUseCase,
            restablecerAjustesUseCase = appContainer.restablecerAjustesUseCase
        )
    }
    val ajustesState by ajustesViewModel.state.collectAsStateWithLifecycle()

    val idioma = Idiomas.normalizar(ajustesState.ajustes.idioma)

    CompositionLocalProvider(LocalAppLocale provides idioma) {
        TemaDishMatch(oscuro = ajustesState.ajustes.temaOscuro) {
            Surface(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {

                    // La autenticación pasa por su ViewModel: App ya no construye
                    // ningún repositorio ni llama a la capa de datos
                    val authViewModel = remember {
                        AuthViewModel(
                            iniciarSesionUseCase = appContainer.iniciarSesionUseCase,
                            registrarUseCase = appContainer.registrarUseCase,
                            cerrarSesionUseCase = appContainer.cerrarSesionUseCase,
                            obtenerCuentaActualUseCase = appContainer.obtenerCuentaActualUseCase,
                            actualizarPerfilUseCase = appContainer.actualizarPerfilUseCase
                        )
                    }
                    val authState by authViewModel.state.collectAsStateWithLifecycle()
                    val cuenta = authState.cuenta

                    // NavController: guarda la pila y ofrece navigate / popBackStack
                    val navController = rememberNavController()
                    val entradaActual by navController.currentBackStackEntryAsState()

                    fun navegarA(ruta: Route) { navController.navigate(ruta) }
                    fun volverAtras() { navController.popBackStack() }
                    fun reiniciarA(ruta: Route) {
                        navController.navigate(ruta) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }

// Dónde estamos ahora (null hasta que el NavHost se dibuja por primera vez)
                    val destino = entradaActual?.destination
                    val enRegistro = destino?.hasRoute<Route.Registro>() == true
                    val enLoginORegistro = enRegistro || destino?.hasRoute<Route.Login>() == true

// Al aparecer una cuenta, salimos del login/registro.
// Quien acaba de registrarse va a rellenar su perfil
                    LaunchedEffect(cuenta, enLoginORegistro) {
                        if (cuenta != null && enLoginORegistro) {
                            reiniciarA(if (enRegistro) Route.Perfil else Route.Principal)
                        }
                    }

// Notificación con la app ya abierta: traduce el texto a una ruta
                    LaunchedEffect(toScreen, cuenta, entradaActual) {
                        if (cuenta != null && entradaActual != null) toScreen?.let { nombre ->
                            val ruta: Route? = when (nombre) {
                                "calendario" -> Route.Calendario
                                "mapa" -> Route.Mapa
                                "ajustes" -> Route.Ajustes
                                "perfil" -> Route.Perfil
                                "principal" -> Route.Principal
                                else -> null
                            }
                            if (ruta != null) navegarA(ruta)
                            onPantallaAbierta()
                        }
                    }

                    val perfil = cuenta?.perfil ?: Perfil()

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

                    var personaElegida by remember { mutableStateOf<Perfil?>(null) }
                    var restauranteElegido by remember { mutableStateOf<Restaurante?>(null) }
                    var planPendiente by remember { mutableStateOf<Pair<Perfil, Restaurante>?>(null) }

                    // Saber si hay una sesión abierta es ahora una operación suspend.
                    // Hasta que se sepa no se dibuja nada: si no, a quien ya había
                    // entrado se le enseñaría el login durante un instante
                    // Hay un instante entre que aparece la cuenta y que el
                    // LaunchedEffect de arriba mueve la pila: sin esta segunda
                    // condición, en ese frame se dibuja el login y se ve un parpadeo
                    // antes de entrar
                    if (authState.comprobandoSesion) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                        return@Surface
                    }



                    // La diapositiva 47 del tema 7 nombra scaleIn, fadeIn, scaleOut y
                    // fadeOut como las transiciones de entrada y salida de un panel.
                    // Puestas aquí valen para toda la navegación: ningún cambio de
                    // pantalla es ya un corte seco, y al volver atrás el gesto se
                    // invierte, que es lo que el usuario espera
                    NavHost(
                        navController = navController,
                        startDestination = if (cuenta != null) Route.Principal else Route.Login,
                        enterTransition = {
                            fadeIn(tween(250)) + scaleIn(tween(250), initialScale = 0.96f)
                        },
                        exitTransition = { fadeOut(tween(200)) },
                        popEnterTransition = { fadeIn(tween(250)) },
                        popExitTransition = {
                            fadeOut(tween(200)) + scaleOut(tween(200), targetScale = 0.96f)
                        }
                    ) {
                        composable<Route.Login> {
                            ConIdioma(idioma) {
                                LoginScreen(
                                    state = authState,
                                    onAction = authViewModel::onAction,
                                    onIrRegistro = {
                                        authViewModel.onAction(AuthAction.LimpiarError)
                                        navegarA(Route.Registro)
                                    }
                                )
                            }
                        }

                        composable<Route.Registro> {
                            ConIdioma(idioma) {
                                RegistroScreen(
                                    state = authState,
                                    onAction = authViewModel::onAction,
                                    onVolverLogin = {
                                        authViewModel.onAction(AuthAction.LimpiarError)
                                        volverAtras()
                                    }
                                )
                            }
                        }

                        composable<Route.Principal> {
                            ConIdioma(idioma) {
                                PaginaPrincipal(
                                    nombre = perfil.nombre,
                                    fotoPerfil = perfil.foto,
                                    proximaCita = calendarioState.todasLasCitas.firstOrNull(),
                                    onIrCalendario = { navegarA(Route.Calendario) },
                                    onIrMapa = { navegarA(Route.Mapa) },
                                    onIrAjustes = { navegarA(Route.Ajustes) },
                                    onIrPerfil = { navegarA(Route.Perfil) },
                                    onIrConocer = {
                                        personaElegida = null
                                        restauranteElegido = null
                                        navegarA(Route.Conocer)
                                    },
                                    onIrRestaurante = {
                                        personaElegida = null
                                        restauranteElegido = null
                                        navegarA(Route.Restaurantes)
                                    }
                                )
                            }
                        }

                        composable<Route.Calendario> {
                            ConIdioma(idioma) {
                                CalendarioScreenRoot(
                                    viewModel = calendarioViewModel,
                                    onVolverClick = {
                                        planPendiente = null
                                        volverAtras()
                                    },
                                    textoPlanPendiente = planPendiente?.let { (p, r) ->
                                        stringResource(Res.string.app_plan_pendiente, p.nombre, r.nom)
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
                                                onGuardado = { segundosHastaElAviso ->
                                                    if (ajustesState.ajustes.avisosCitas) {
                                                        scope.launch {
                                                            onProgramarRecordatorio(
                                                                getString(Res.string.notif_confirmacion_titulo),
                                                                getString(
                                                                    Res.string.notif_plan_mensaje,
                                                                    plan.first.nombre, plan.second.nom, dia, horaElegida
                                                                ),
                                                                SIN_RETRASO
                                                            )
                                                            if (segundosHastaElAviso != null) {
                                                                onProgramarRecordatorio(
                                                                    getString(Res.string.notif_recordatorio_titulo),
                                                                    getString(
                                                                        Res.string.notif_recordatorio_mensaje,
                                                                        plan.first.nombre, plan.second.nom, horaElegida
                                                                    ),
                                                                    segundosHastaElAviso
                                                                )
                                                            }
                                                        }
                                                    }
                                                    planPendiente = null
                                                    personaElegida = null
                                                    restauranteElegido = null
                                                    reiniciarA(Route.Principal)
                                                }
                                            )
                                        }
                                    }
                                )
                            }
                        }

                        composable<Route.Mapa> {
                            ConIdioma(idioma) {
                                MapaScreenRoot(
                                    viewModel = mapaViewModel,
                                    onVolverClick = { volverAtras() }
                                )
                            }
                        }

                        composable<Route.Ajustes> {
                            ConIdioma(idioma) {
                                AjustesScreenRoot(
                                    viewModel = ajustesViewModel,
                                    onVolverClick = { volverAtras() }
                                )
                            }
                        }

                        composable<Route.Perfil> {
                            ConIdioma(idioma) {
                                val perfilViewModel = remember {
                                    PerfilViewModel(
                                        perfilInicial = perfil,
                                        guardarPerfil = { authViewModel.onAction(AuthAction.GuardarPerfil(it)) }
                                    )
                                }
                                PerfilScreenRoot(
                                    viewModel = perfilViewModel,
                                    onVolverClick = {
                                        if (!navController.popBackStack()) {
                                            reiniciarA(Route.Principal)
                                        }
                                    },
                                    onCerrarSesion = {
                                        authViewModel.onAction(AuthAction.CerrarSesion)
                                        personaElegida = null
                                        restauranteElegido = null
                                        planPendiente = null
                                        reiniciarA(Route.Login)
                                    }
                                )
                            }
                        }

                        composable<Route.Restaurantes> {
                            ConIdioma(idioma) {
                                RestaurantesScreenRoot(
                                    viewModel = restaurantesViewModel,
                                    miPerfil = perfil,
                                    persona = personaElegida,
                                    onVolverClick = {
                                        personaElegida = null
                                        volverAtras()
                                    },
                                    onCrearRestauranteClick = { navegarA(Route.CrearRestaurante) },
                                    onElegir = { r, luegoPersona ->
                                        restauranteElegido = r
                                        if (personaElegida != null) {
                                            navegarA(Route.Recomendacion)
                                        } else if (luegoPersona) {
                                            navegarA(Route.Conocer)
                                        } else {
                                            navegarA(Route.Recomendacion)
                                        }
                                    }
                                )
                            }
                        }

                        composable<Route.CrearRestaurante> {
                            ConIdioma(idioma) {
                                CrearRestauranteScreen(
                                    onVolverClick = { volverAtras() },
                                    onGuardarRestaurante = { nuevo ->
                                        restaurantesViewModel.agregarRestaurante(nuevo)
                                        volverAtras()
                                    }
                                )
                            }
                        }

                        composable<Route.Conocer> {
                            ConIdioma(idioma) {
                                ConocerScreenRoot(
                                    viewModel = conocerViewModel,
                                    miPerfil = perfil,
                                    restaurante = restauranteElegido,
                                    onVolverClick = {
                                        restauranteElegido = null
                                        volverAtras()
                                    },
                                    onQuedar = { p ->
                                        personaElegida = p
                                        if (restauranteElegido != null) {
                                            navegarA(Route.Recomendacion)
                                        } else {
                                            navegarA(Route.Restaurantes)
                                        }
                                    }
                                )
                            }
                        }

                        composable<Route.Recomendacion> {
                            ConIdioma(idioma) {
                                RecomendacionPlatoScreenRoot(
                                    viewModel = recomendacionViewModel,
                                    miPerfil = perfil,
                                    persona = personaElegida,
                                    restaurante = restauranteElegido,
                                    onVolverClick = { volverAtras() },
                                    onConfirmarPlan = {
                                        val p = personaElegida
                                        val r = restauranteElegido
                                        if (p != null && r != null) {
                                            planPendiente = p to r
                                            navegarA(Route.Calendario)
                                        } else {
                                            reiniciarA(Route.Principal)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
