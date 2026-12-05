package com.pad.dishmatch.features.conocer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pad.dishmatch.features.conocer.presentation.ConocerAction
import com.pad.dishmatch.features.conocer.presentation.ConocerState
import com.pad.dishmatch.features.conocer.presentation.ConocerViewModel
import com.pad.dishmatch.model.AdjPersonas
import com.pad.dishmatch.model.AdjPlato
import com.pad.dishmatch.model.Perfil
import com.pad.dishmatch.model.Restaurante
import org.jetbrains.compose.resources.stringResource

/**
 * Conecta el ViewModel con la pantalla pura.
 *
 * Es el único sitio de la pantalla que conoce al ViewModel: así la vista de
 * abajo se puede dibujar sola, sin nada detrás, y se deja probar aparte.
 */
@Composable
fun ConocerScreenRoot(
    viewModel: ConocerViewModel,
    miPerfil: Perfil,
    restaurante: Restaurante?,
    onVolverClick: () -> Unit,
    onQuedar: (Perfil) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Se vuelve a buscar si cambia el perfil o el restaurante elegido
    LaunchedEffect(miPerfil, restaurante) {
        viewModel.cargar(miPerfil, restaurante)
    }

    // La navegación la dispara el estado, no el botón: así solo se navega
    // cuando la propuesta se ha enviado de verdad
    LaunchedEffect(state.quedadaConfirmada) {
        state.quedadaConfirmada?.let { persona ->
            onQuedar(persona)
            viewModel.quedadaGestionada()
        }
    }

    ConocerScreen(
        state = state,
        onAction = viewModel::onAction,
        onVolverClick = onVolverClick,
        restaurante = restaurante
    )
}

/** Vista pura: recibe el estado y devuelve acciones, no tiene lógica propia. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConocerScreen(
    state: ConocerState,
    onAction: (ConocerAction) -> Unit,
    onVolverClick: () -> Unit,
    restaurante: Restaurante?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(onClick = onVolverClick) { Text("← Volver") }

        if (restaurante != null) {
            Text("Cita en ${restaurante.nom}: personas que encajan")
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(
                checked = state.usarPerfil,
                onCheckedChange = { onAction(ConocerAction.CambiarUsarPerfil(it)) }
            )
            Text("Usar los gustos de mi perfil")
        }

        // Con los gustos del perfil activos, los filtros manuales sobran
        if (!state.usarPerfil) {
            Text("Filtrar por dieta:")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (dieta in listOf(AdjPlato.VEGANO, AdjPlato.VEGETARIANO, AdjPlato.PROTEINA)) {
                    FilterChip(
                        selected = state.filtroDieta == dieta,
                        onClick = {
                            val nuevo = if (state.filtroDieta == dieta) null else dieta
                            onAction(ConocerAction.CambiarFiltroDieta(nuevo))
                        },
                        label = { Text(stringResource(dieta.adj)) }
                    )
                }
            }

            Text("Filtrar por personalidad:")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (personalidad in AdjPersonas.entries) {
                    FilterChip(
                        selected = state.filtroPersonalidad == personalidad,
                        onClick = {
                            val nuevo =
                                if (state.filtroPersonalidad == personalidad) null else personalidad
                            onAction(ConocerAction.CambiarFiltroPersonalidad(nuevo))
                        },
                        label = { Text(stringResource(personalidad.adj)) }
                    )
                }
            }
        }

        if (state.cargando) {
            CircularProgressIndicator()
        }

        state.error?.let { aviso ->
            Text(aviso, color = MaterialTheme.colorScheme.error)
        }

        val actual = state.actual
        if (actual == null) {
            if (!state.cargando) {
                Text("Ya has visto a todos, no te pases de ligón")
                Button(onClick = { onAction(ConocerAction.VolverAVer) }) {
                    Text("Volver a ver")
                }
            }
        } else {
            TarjetaPersona(
                persona = actual,
                coincidencias = state.coincidenciasDeDieta(actual),
                restaurante = restaurante,
                onPasar = { onAction(ConocerAction.Pasar) },
                onQuedar = { onAction(ConocerAction.Quedar(actual)) }
            )
        }
    }
}

/** Tarjeta de la persona que se está enseñando ahora mismo. */
@Composable
private fun TarjetaPersona(
    persona: Perfil,
    coincidencias: Int,
    restaurante: Restaurante?,
    onPasar: () -> Unit,
    onQuedar: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "${persona.nombre}, ${persona.edad} años",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(persona.biografia)
            Text("Dieta: " + persona.dieta.joinToString { it.adj })
            Text("Personalidad: " + persona.personalidad.joinToString { it.adj })
            Text("Coincidís en $coincidencias gustos de dieta")

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onPasar) { Text("Pasar") }
                Button(onClick = onQuedar) {
                    Text(
                        if (restaurante != null) "¿Aceptar cita en ${restaurante.nom}?"
                        else "🍽️¡Quedar!"
                    )
                }
            }
        }
    }
}
