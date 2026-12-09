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
import com.pad.dishmatch.features.miperfil.domain.model.AdjPersonas
import com.pad.dishmatch.features.restaurantes.domain.model.AdjPlato
import com.pad.dishmatch.features.miperfil.domain.model.Perfil
import com.pad.dishmatch.features.restaurantes.domain.model.Restaurante

import dishmatch.shared.generated.resources.Res
import dishmatch.shared.generated.resources.common_volver
import dishmatch.shared.generated.resources.conocer_aceptar_cita
import dishmatch.shared.generated.resources.conocer_cita_en
import dishmatch.shared.generated.resources.conocer_coincidencias
import dishmatch.shared.generated.resources.conocer_dieta
import dishmatch.shared.generated.resources.conocer_filtrar_dieta
import dishmatch.shared.generated.resources.conocer_filtrar_personalidad
import dishmatch.shared.generated.resources.conocer_nombre_edad
import dishmatch.shared.generated.resources.conocer_pasar
import dishmatch.shared.generated.resources.conocer_personalidad
import dishmatch.shared.generated.resources.conocer_quedar
import dishmatch.shared.generated.resources.conocer_todos_vistos
import dishmatch.shared.generated.resources.conocer_usar_perfil
import dishmatch.shared.generated.resources.conocer_volver_a_ver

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
        OutlinedButton(onClick = onVolverClick) { Text(stringResource(Res.string.common_volver)) }

        if (restaurante != null) {
            Text(stringResource(Res.string.conocer_cita_en, restaurante.nom))
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(
                checked = state.usarPerfil,
                onCheckedChange = { onAction(ConocerAction.CambiarUsarPerfil(it)) }
            )
            Text(stringResource(Res.string.conocer_usar_perfil))
        }

        // Con los gustos del perfil activos, los filtros manuales sobran
        if (!state.usarPerfil) {
        //antes estaban predefinidas ahora salen todas
            Text(stringResource(Res.string.conocer_filtrar_dieta))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (dieta in AdjPlato.entries) {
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

            Text(stringResource(Res.string.conocer_filtrar_personalidad))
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
                Text(stringResource(Res.string.conocer_todos_vistos))
                Button(onClick = { onAction(ConocerAction.VolverAVer) }) {
                    Text(stringResource(Res.string.conocer_volver_a_ver))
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
                text = stringResource(Res.string.conocer_nombre_edad, persona.nombre, persona.edad),
                style = MaterialTheme.typography.headlineSmall
            )
            Text(persona.biografia)
            Text(stringResource(Res.string.conocer_dieta, persona.dieta.map {stringResource(it.adj) }))
            Text(stringResource(Res.string.conocer_personalidad, persona.personalidad.map { stringResource(it.adj) }))
            Text(stringResource(Res.string.conocer_coincidencias, coincidencias))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onPasar) { Text(stringResource(Res.string.conocer_pasar)) }
                Button(onClick = onQuedar) {
                    Text(
                        if (restaurante != null) stringResource(Res.string.conocer_aceptar_cita,restaurante.nom)
                        else stringResource(Res.string.conocer_quedar)
                    )
                }
            }
        }
    }
}
