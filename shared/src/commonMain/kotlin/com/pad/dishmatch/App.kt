package com.pad.dishmatch

import com.pad.dishmatch.features.miperfil.presentation.PerfilViewModel
import com.pad.dishmatch.features.miperfil.ui.PerfilScreenRoot

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pad.dishmatch.di.AppContainer
import com.pad.dishmatch.di.DefaultAppContainer
import com.pad.dishmatch.features.ajustes.presentation.AjustesViewModel
import com.pad.dishmatch.features.ajustes.ui.AjustesScreenRoot
import com.pad.dishmatch.features.autentificacion.presentation.AuthAction
import com.pad.dishmatch.features.autentificacion.presentation.AuthViewModel
import com.pad.dishmatch.features.autentificacion.ui.LoginScreen
import com.pad.dishmatch.features.autentificacion.ui.RegistroScreen
import com.pad.dishmatch.features.calendario.ui.CalendarioScreenRoot
import com.pad.dishmatch.features.calendario.presentation.CalendarioViewModel
import com.pad.dishmatch.features.conocer.presentation.ConocerViewModel
import com.pad.dishmatch.features.conocer.ui.ConocerScreenRoot
import com.pad.dishmatch.features.mapa.presentation.MapaViewModel
import com.pad.dishmatch.features.mapa.ui.MapaScreenRoot
import com.pad.dishmatch.features.restaurantes.ui.CrearRestauranteScreen
import com.pad.dishmatch.features.restaurantes.presentation.RecomendacionPlatoViewModel
import com.pad.dishmatch.features.restaurantes.presentation.RestaurantesViewModel
import com.pad.dishmatch.features.restaurantes.ui.RecomendacionPlatoScreenRoot
import com.pad.dishmatch.features.restaurantes.ui.RestaurantesScreenRoot
import com.pad.dishmatch.features.miperfil.domain.model.Perfil
import com.pad.dishmatch.features.restaurantes.domain.model.Restaurante

import com.pad.dishmatch.features.home.presentation.PaginaPrincipal
import com.pad.dishmatch.core.ui.theme.TemaDishMatch

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import com.pad.dishmatch.core.ui.language.LocalAppLocale
import androidx.compose.runtime.rememberCoroutineScope
import com.pad.dishmatch.features.ajustes.domain.model.Idiomas
import com.pad.dishmatch.features.miperfil.ui.PerfilScreenRoot
import kotlinx.coroutines.launch

import dishmatch.shared.generated.resources.Res
import dishmatch.shared.generated.resources.app_plan_pendiente
import dishmatch.shared.generated.resources.notif_confirmacion_titulo
import dishmatch.shared.generated.resources.notif_plan_mensaje
import dishmatch.shared.generated.resources.notif_recordatorio_mensaje
import dishmatch.shared.generated.resources.notif_recordatorio_titulo

import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.getString

/*la confirmación tiene que salir en cuanto se guarda el plan. */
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

                    // Pila de navegacion (Backstack LIFO)
                    val pilaNavegacion = remember {
                        mutableStateListOf("login")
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

                    // Entrar y registrarse ya no son inmediatos, así que la navegación
                    // reacciona a que aparezca una cuenta en vez de hacerse dentro de
                    // la lambda de la pantalla
                    LaunchedEffect(cuenta) {
                        if (cuenta != null && (pantallaActual == "login" || pantallaActual == "registro")) {
                            // Quien acaba de registrarse va a rellenar su perfil
                            reiniciarA(if (pantallaActual == "registro") "perfil" else "principal")
                        }
                    }

                    LaunchedEffect(toScreen, cuenta) {
                        if (cuenta != null) toScreen?.let {
                            navegarA(it)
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
                    val sesionAbiertaPeroTodaviaEnLogin = cuenta != null &&
                            (pantallaActual == "login" || pantallaActual == "registro")

                    if (authState.comprobandoSesion || sesionAbiertaPeroTodaviaEnLogin) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                        return@Surface
                    }

                    key(idioma) {
                        when (pantallaActual) {
                            "login" -> LoginScreen(
                                state = authState,
                                onAction = authViewModel::onAction,
                                onIrRegistro = {
                                    authViewModel.onAction(AuthAction.LimpiarError)
                                    navegarA("registro")
                                }
                            )

                            "registro" -> RegistroScreen(
                                state = authState,
                                onAction = authViewModel::onAction,
                                onVolverLogin = {
                                    authViewModel.onAction(AuthAction.LimpiarError)
                                    volverAtras()
                                }
                            )

                            "principal" -> PaginaPrincipal(
                                proximaCita = calendarioState.todasLasCitas.firstOrNull(),
                                onIrCalendario = { navegarA("calendario") },
                                onIrMapa = { navegarA("mapa") },
                                onIrAjustes = { navegarA("ajustes") },
                                onIrPerfil = { navegarA("perfil") },
                                onIrConocer = {
                                    personaElegida = null; restauranteElegido =
                                    null; navegarA("conocer")
                                },
                                onIrRestaurante = {
                                    personaElegida = null; restauranteElegido =
                                    null; navegarA("restaurante")
                                }
                            )

                            "calendario" -> CalendarioScreenRoot(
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
                                            // Solo si la cita se ha guardado de verdad: así no
                                            // se programa un aviso de un plan que no existe
                                            onGuardado = { segundosHastaElAviso ->
                                                // Solo si el usuario quiere avisos de citas
                                                if (ajustesState.ajustes.avisosCitas) {

                                                    // Dos avisos con dos propósitos: la
                                                    // confirmación sale enseguida y dice que
                                                    // el plan ha quedado guardado
                                                    scope.launch {
                                                        onProgramarRecordatorio(
                                                            getString(Res.string.notif_confirmacion_titulo),
                                                            getString(
                                                                Res.string.notif_plan_mensaje,
                                                                plan.first.nombre,
                                                                plan.second.nom,
                                                                dia,
                                                                horaElegida
                                                            ),
                                                            SIN_RETRASO
                                                        )

                                                        // Y el recordatorio, que llega media hora
                                                        // antes. Llega null si la cita no admite
                                                        // aviso: entonces solo va la confirmación
                                                        if (segundosHastaElAviso != null) {
                                                            onProgramarRecordatorio(
                                                                getString(Res.string.notif_recordatorio_titulo),
                                                                getString(
                                                                    Res.string.notif_recordatorio_mensaje,
                                                                    plan.first.nombre,
                                                                    plan.second.nom,
                                                                    horaElegida
                                                                ),
                                                                segundosHastaElAviso
                                                            )
                                                        }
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

                            "perfil" -> {
                                val perfilViewModel = remember {
                                    PerfilViewModel(
                                        perfilInicial = perfil,
                                        guardarPerfil = { authViewModel.onAction(AuthAction.GuardarPerfil(it)) }
                                    )
                                }
                                PerfilScreenRoot(
                                    viewModel = perfilViewModel,
                                    onVolverClick = { volverAtras() },
                                    onCerrarSesion = {
                                        authViewModel.onAction(AuthAction.CerrarSesion)
                                        personaElegida = null
                                        restauranteElegido = null
                                        planPendiente = null
                                        reiniciarA("login")
                                    }
                                )
                            }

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

                            else -> Unit
                        }
                    }
                }
            }
        }
    }
}
