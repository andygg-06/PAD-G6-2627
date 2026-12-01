package com.pad.dishmatch.features.restaurantes.ui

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
import com.pad.dishmatch.model.AdjRestaurante
import com.pad.dishmatch.model.Perfil
import com.pad.dishmatch.model.Restaurante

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
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RestaurantesScreen(
    state: RestaurantesState,
    onAction: (RestaurantesAction) -> Unit,
    onVolverClick: () -> Unit,
    onCrearRestauranteClick: () -> Unit,
    onElegir: (Restaurante, Boolean) -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Desde la carta, "Volver" cierra la carta; desde la lista, sale
            OutlinedButton(onClick = {
                if (state.abierto != null) onAction(RestaurantesAction.CerrarCarta)
                else onVolverClick()
            }) { Text("← Volver") }

            if (state.abierto == null) {
                Button(onClick = onCrearRestauranteClick) {
                    Text("+ Añadir local")
                }
            }
        }

        if (state.persona != null) {
            Text(
                text = "Quedada con ${state.persona.nombre}: restaurantes recomendados",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        state.error?.let { aviso ->
            Text(aviso, color = MaterialTheme.colorScheme.error)
        }

        val abierto = state.abierto
        if (abierto == null) {
            ListaDeLocales(state = state, onAction = onAction)
        } else {
            CartaDelLocal(
                restaurante = abierto,
                mostrarCita = state.persona != null,
                onElegir = { onElegir(abierto, state.luegoPersona) }
            )
        }
    }
}

/** Buscador, filtros y resultados. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ListaDeLocales(
    state: RestaurantesState,
    onAction: (RestaurantesAction) -> Unit
) {
    // Buscador por nombre
    OutlinedTextField(
        value = state.texto,
        onValueChange = { onAction(RestaurantesAction.CambiarTexto(it)) },
        label = { Text("Buscar restaurante por nombre") },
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
                    text = "Rango de precio:",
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
    Text("Estilos de comida:", style = MaterialTheme.typography.titleSmall)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (estilo in AdjRestaurante.entries) {
            FilterChip(
                selected = estilo in state.estilosSeleccionados,
                onClick = { onAction(RestaurantesAction.AlternarEstilo(estilo)) },
                label = { Text(estilo.adj) }
            )
        }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Switch(
            checked = state.soloAptos,
            onCheckedChange = { onAction(RestaurantesAction.CambiarSoloAptos(it)) }
        )
        Spacer(Modifier.width(8.dp))
        Text("Solo platos que encajen con mi dieta")
    }

    // Sin acompañante todavía, se puede pedir elegirlo después
    if (state.persona == null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(
                checked = state.luegoPersona,
                onCheckedChange = { onAction(RestaurantesAction.CambiarLuegoPersona(it)) }
            )
            Spacer(Modifier.width(8.dp))
            Text("Después, elegir con quién quedar")
        }
    }

    Text(
        text = "${state.restaurantes.size} locales encontrados",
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
                    text = "No hay restaurantes con estos filtros",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Prueba a ampliar el presupuesto o quitar algún estilo",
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
                .clickable { onAction(RestaurantesAction.AbrirCarta(local)) },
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
                    text = local.estilosRestaurante.joinToString { it.adj },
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
        text = "${restaurante.ubicacion} · Presupuesto aproximado: " +
            "${restaurante.precioMin} - ${restaurante.precioMax} €",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(8.dp))
    Text("Carta digital:", style = MaterialTheme.typography.titleMedium)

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
                        text = plato.tipo.joinToString { it.adj },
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
        Text(if (mostrarCita) "Elegir este local para la cita" else "Elegir este local")
    }
}
