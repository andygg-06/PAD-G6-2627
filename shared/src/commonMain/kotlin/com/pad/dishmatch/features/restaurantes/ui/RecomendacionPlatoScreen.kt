package com.pad.dishmatch.features.restaurantes.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pad.dishmatch.features.restaurantes.presentation.RecomendacionPlatoState
import com.pad.dishmatch.features.restaurantes.presentation.RecomendacionPlatoViewModel
import com.pad.dishmatch.features.miperfil.domain.model.Perfil
import com.pad.dishmatch.features.restaurantes.domain.model.Restaurante

import dishmatch.shared.generated.resources.Res
import dishmatch.shared.generated.resources.common_volver
import dishmatch.shared.generated.resources.reco_acompanante
import dishmatch.shared.generated.resources.reco_apto
import dishmatch.shared.generated.resources.reco_confirmar
import dishmatch.shared.generated.resources.reco_destacado
import dishmatch.shared.generated.resources.reco_otros
import dishmatch.shared.generated.resources.reco_plato_sugerido
import dishmatch.shared.generated.resources.reco_restaurante
import dishmatch.shared.generated.resources.reco_titulo

import org.jetbrains.compose.resources.stringResource

/** Conecta el ViewModel con la pantalla pura. */
@Composable
fun RecomendacionPlatoScreenRoot(
    viewModel: RecomendacionPlatoViewModel,
    miPerfil: Perfil,
    persona: Perfil?,
    restaurante: Restaurante?,
    onVolverClick: () -> Unit,
    onConfirmarPlan: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Recalcula la recomendación cuando cambia el perfil, la persona o el restaurante
    LaunchedEffect(miPerfil, persona, restaurante) {
        viewModel.cargar(miPerfil, persona, restaurante)
    }

    RecomendacionPlatoScreen(
        state = state,
        onVolverClick = onVolverClick,
        onConfirmarPlan = onConfirmarPlan
    )
}

/** Vista pura: solo dibuja lo que le llega en el estado. */
@Composable
fun RecomendacionPlatoScreen(
    state: RecomendacionPlatoState,
    onVolverClick: () -> Unit,
    onConfirmarPlan: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedButton(onClick = onVolverClick) {
            Text(stringResource(Res.string.common_volver))
        }

        Text(
            text = stringResource(Res.string.reco_titulo),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        // Resumen del contexto de la quedada
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                state.restaurante?.let { local ->
                    Text(
                        text = stringResource(Res.string.reco_restaurante, local.nom, local.ubicacion),
                        fontWeight = FontWeight.SemiBold
                    )
                }
                state.persona?.let { acompanante ->
                    Text(
                        text = stringResource(Res.string.reco_acompanante, acompanante.nombre),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        state.error?.let { aviso ->
            Text(aviso, color = MaterialTheme.colorScheme.error)
        }

        // Tarjeta principal con el plato mejor adaptado al usuario
        val recomendado = state.platoRecomendado
        if (recomendado != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.reco_plato_sugerido),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = recomendado.nom,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${recomendado.precio} €",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (etiqueta in recomendado.tipo) {
                            SuggestionChip(
                                onClick = { },
                                label = { Text(stringResource(etiqueta.adj)) }
                            )
                        }
                    }

                    // El porqué de la recomendación, calculado sobre el perfil
                    if (state.motivos.isNotEmpty()) {
                        Text(
                            text = stringResource(
                                Res.string.reco_apto,
                                state.motivos.map { stringResource(it.adj) }.joinToString()
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    } else {
                        Text(
                            text = stringResource(Res.string.reco_destacado),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // Resto de platos disponibles en la carta del restaurante
        if (state.otrosPlatos.isNotEmpty()) {
            Text(
                text = stringResource(Res.string.reco_otros),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            for (plato in state.otrosPlatos) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(plato.nom, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = plato.tipo.map{ stringResource(it.adj) }.joinToString(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text("${plato.precio} €", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Pasa al calendario para elegir fecha y hora de la quedada
        Button(
            onClick = onConfirmarPlan,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(Res.string.reco_confirmar))
        }
    }
}
