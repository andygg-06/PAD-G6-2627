package com.pad.dishmatch.features.restaurantes.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pad.dishmatch.features.restaurantes.presentation.RestaurantesAction
import com.pad.dishmatch.features.restaurantes.presentation.RestaurantesState
import com.pad.dishmatch.features.restaurantes.presentation.RestaurantesViewModel
import com.pad.dishmatch.features.restaurantes.domain.model.AdjRestaurante
import com.pad.dishmatch.features.miperfil.domain.model.Perfil
import com.pad.dishmatch.features.restaurantes.domain.model.Restaurante

import dishmatch.shared.generated.resources.Res
import dishmatch.shared.generated.resources.common_volver
import dishmatch.shared.generated.resources.restaurante_ampliar_filtros
import dishmatch.shared.generated.resources.restaurante_anadir_local
import dishmatch.shared.generated.resources.restaurante_buscar
import dishmatch.shared.generated.resources.restaurante_carta_digital
import dishmatch.shared.generated.resources.restaurante_elegir_local
import dishmatch.shared.generated.resources.restaurante_elegir_local_cita
import dishmatch.shared.generated.resources.restaurante_encontrados
import dishmatch.shared.generated.resources.restaurante_estilo_comida
import dishmatch.shared.generated.resources.restaurante_luego_persona
import dishmatch.shared.generated.resources.restaurante_no_filtros
import dishmatch.shared.generated.resources.restaurante_presupuesto_aprox
import dishmatch.shared.generated.resources.restaurante_quedada_con
import dishmatch.shared.generated.resources.restaurante_rango_precio
import dishmatch.shared.generated.resources.restaurante_solo_aptos
import org.jetbrains.compose.resources.stringResource
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import dishmatch.shared.generated.resources.restaurante_selecciona_local
/** Conecta el ViewModel con la pantalla pura. */
@Composable
fun RestaurantesScreenRoot(
    viewModel: RestaurantesViewModel,
    miPerfil: Perfil,
    persona: Perfil?,
    onVolverClick: () -> Unit,
    onCrearRestauranteClick: () -> Unit = {},
    onElegir: (Restaurante, Boolean) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(miPerfil, persona) {
        viewModel.cargar(miPerfil, persona)
    }

    RestaurantesScreen(
        state = state,
        onAction = viewModel::onAction,
        onVolverClick = onVolverClick,
        onCrearRestauranteClick = onCrearRestauranteClick,
        onElegir = onElegir
    )
}

/** Vista pura: dibuja el estado y devuelve acciones. */
/**
 * Vista pura: dibuja el estado y devuelve acciones.
 *
 * Usa el diseño lista-detalle: en pantallas anchas (escritorio, web) se ven a la
 * vez la lista de locales y la carta del elegido; en pantallas estrechas
 * (móvil) se ve un panel cada vez y se navega de uno a otro.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun RestaurantesScreen(
    state: RestaurantesState,
    onAction: (RestaurantesAction) -> Unit,
    onVolverClick: () -> Unit,
    onCrearRestauranteClick: () -> Unit,
    onElegir: (Restaurante, Boolean) -> Unit
) {
    // El navigator gestiona qué panel se ve. Hace de NavController de este diseño
    // y guarda como clave el nombre del local seleccionado
    val navigator = rememberListDetailPaneScaffoldNavigator<String>()

    // navigateTo y navigateBack se lanzan en una corrutina
    val scope = rememberCoroutineScope()

    // Con pantalla estrecha y la carta abierta, "Volver" regresa a la lista
    val carta_abierta = navigator.canNavigateBack()

    // Local cuya carta se muestra: se busca por la clave que guarda el navigator
    val localSeleccionado = navigator.currentDestination?.contentKey?.let { clave ->
        state.restaurantes.firstOrNull { it.nom == clave }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Cabecera común a los dos paneles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(onClick = {
                if (carta_abierta) scope.launch { navigator.navigateBack() }
                else onVolverClick()
            }) { Text(stringResource(Res.string.common_volver)) }

            if (!carta_abierta) {
                Button(onClick = onCrearRestauranteClick) {
                    Text(stringResource(Res.string.restaurante_anadir_local))
                }
            }
        }

        if (state.persona != null) {
            Text(
                text = stringResource(Res.string.restaurante_quedada_con, state.persona.nombre),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        state.error?.let { aviso ->
            Text(aviso, color = MaterialTheme.colorScheme.error)
        }


        ListDetailPaneScaffold(
            modifier = Modifier.weight(1f),
            directive = navigator.scaffoldDirective,
            value = navigator.scaffoldValue,
            listPane = {
                // Panel de la lista: al pulsar un local se navega al panel de detalle
                AnimatedPane {
                    Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ListaDeLocales(
                            state = state,
                            onAction = onAction,
                            onLocalClick = { local ->
                                scope.launch {
                                    navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, local.nom)
                                }
                            }
                        )
                    }
                }
            },
            detailPane = {
                // Panel de detalle: la carta del local elegido
                AnimatedPane {
                    Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (localSeleccionado != null) {
                            CartaDelLocal(
                                restaurante = localSeleccionado,
                                mostrarCita = state.persona != null,
                                onElegir = { onElegir(localSeleccionado, state.luegoPersona) }
                            )
                        } else {
                            // En escritorio el panel está a la vista aunque no haya elección
                            Text(
                                text = stringResource(Res.string.restaurante_selecciona_local),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        )

    }
}

/** Buscador, filtros y resultados. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ListaDeLocales(
    state: RestaurantesState,
    onAction: (RestaurantesAction) -> Unit,
    onLocalClick: (Restaurante) -> Unit
) {
    // Buscador por nombre
    OutlinedTextField(
        value = state.texto,
        onValueChange = { onAction(RestaurantesAction.CambiarTexto(it)) },
        label = { Text(stringResource(Res.string.restaurante_buscar)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )

    // Deslizable de precios
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.restaurante_rango_precio),
                    style = MaterialTheme.typography.titleSmall
                )
                val maxTexto =
                    if (state.precioMax >= 50f) "50+ €" else "${state.precioMax.toInt()} €"
                Text(
                    text = "${state.precioMin.toInt()} € — $maxTexto",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            RangeSlider(
                value = state.precioMin..state.precioMax,
                onValueChange = { rango ->
                    onAction(RestaurantesAction.CambiarPrecio(rango.start, rango.endInclusive))
                },
                valueRange = 0f..50f,
                steps = 9
            )
        }
    }

    // Selección múltiple de estilos
    Text(stringResource(Res.string.restaurante_estilo_comida), style = MaterialTheme.typography.titleSmall)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (estilo in AdjRestaurante.entries) {
            FilterChip(
                selected = estilo in state.estilosSeleccionados,
                onClick = { onAction(RestaurantesAction.AlternarEstilo(estilo)) },
                label = { Text(stringResource(estilo.adj)) }
            )
        }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Switch(
            checked = state.soloAptos,
            onCheckedChange = { onAction(RestaurantesAction.CambiarSoloAptos(it)) }
        )
        Spacer(Modifier.width(8.dp))
        Text(stringResource(Res.string.restaurante_solo_aptos))
    }

    // Sin acompañante todavía, se puede pedir elegirlo después
    if (state.persona == null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(
                checked = state.luegoPersona,
                onCheckedChange = { onAction(RestaurantesAction.CambiarLuegoPersona(it)) }
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(Res.string.restaurante_luego_persona))
        }
    }

    Text(
        text = stringResource(Res.string.restaurante_encontrados, state.restaurantes.size),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    if (state.restaurantes.isEmpty() && !state.cargando) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(Res.string.restaurante_no_filtros),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(Res.string.restaurante_ampliar_filtros),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    for (local in state.restaurantes) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                //cambiado
                .clickable { onLocalClick(local) },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(local.nom, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${local.precioMin} - ${local.precioMax} €",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = local.ubicacion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = local.estilosRestaurante.map {stringResource(it.adj)}.joinToString(),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

/** Vista de detalle: la carta digital del local. */
@Composable
private fun CartaDelLocal(
    restaurante: Restaurante,
    mostrarCita: Boolean,
    onElegir: () -> Unit
) {
    Text(restaurante.nom, style = MaterialTheme.typography.headlineSmall)
    Text(
        text = stringResource(Res.string.restaurante_presupuesto_aprox,restaurante.ubicacion, restaurante.precioMin, restaurante.precioMax),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(8.dp))
    Text(stringResource(Res.string.restaurante_carta_digital), style = MaterialTheme.typography.titleMedium)

    for (plato in restaurante.carta) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(plato.nom, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = plato.tipo.map { stringResource(it.adj) }.joinToString(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${plato.precio} €",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    Spacer(Modifier.height(10.dp))
    Button(
        onClick = onElegir,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            if (mostrarCita) stringResource(Res.string.restaurante_elegir_local_cita)
            else stringResource(Res.string.restaurante_elegir_local))
    }
}
