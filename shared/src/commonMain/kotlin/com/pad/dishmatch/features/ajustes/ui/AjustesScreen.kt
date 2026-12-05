package com.pad.dishmatch.features.ajustes.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pad.dishmatch.features.ajustes.domain.model.Idiomas
import com.pad.dishmatch.features.ajustes.presentation.AjustesAction
import com.pad.dishmatch.features.ajustes.presentation.AjustesState
import com.pad.dishmatch.features.ajustes.presentation.AjustesViewModel

import dishmatch.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

/**
 * ScreenRoot: Conecta el ViewModel con la pantalla composable pura
 */
@Composable
fun AjustesScreenRoot(
    viewModel: AjustesViewModel,
    onVolverClick: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AjustesScreen(
        state = state,
        onAction = viewModel::onAction,
        onVolverClick = onVolverClick
    )
}

/**
 * Vista pura de Ajustes según la Sección 3.1 y Requisitos Técnicos del Documento de Diseño
 */
@Composable
fun AjustesScreen(
    state: AjustesState,
    onAction: (AjustesAction) -> Unit,
    onVolverClick: () -> Unit
) {
    Scaffold(
        topBar = {
            // El boton arriba y el titulo debajo: asi el titulo nunca
            // se queda sin sitio ni se mete debajo del boton
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp)
            ) {
                OutlinedButton(onClick = onVolverClick) {
                    Text(stringResource(Res.string.common_volver))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(Res.string.ajustes_titulo),
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // SECCIÓN: APARIENCIA
            item {
                Text(
                    text = stringResource(Res.string.ajustes_seccion_apariencia),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(stringResource(Res.string.ajustes_modo_oscuro), fontWeight = FontWeight.SemiBold)
                            }
                            Switch(
                                checked = state.ajustes.temaOscuro,
                                onCheckedChange = { onAction(AjustesAction.CambiarTemaOscuro(it)) }
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(stringResource(Res.string.ajustes_idioma), fontWeight = FontWeight.SemiBold)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                for ((codigo, etiqueta) in listOf(
                                    Idiomas.ES to "ES", Idiomas.EN to "EN", Idiomas.IT to "IT"
                                )) {
                                    FilterChip(
                                        selected = state.ajustes.idioma == codigo,
                                        onClick = { onAction(AjustesAction.CambiarIdioma(codigo)) },
                                        label = { Text(etiqueta) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // SECCIÓN: NOTIFICACIONES
            item {
                Text(
                    text = stringResource(Res.string.ajustes_seccion_notificaciones),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(stringResource(Res.string.ajustes_notif_matches), fontWeight = FontWeight.SemiBold)
                                Text(stringResource(Res.string.ajustes_notif_matches_desc), fontSize = 12.sp, color = Color.Gray)
                            }
                            Switch(
                                checked = state.ajustes.notificacionesHabilitadas,
                                onCheckedChange = { onAction(AjustesAction.CambiarNotificaciones(it)) }
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(stringResource(Res.string.ajustes_recordatorios), fontWeight = FontWeight.SemiBold)
                                Text(stringResource(Res.string.ajustes_recordatorios_desc), fontSize = 12.sp, color = Color.Gray)
                            }
                            Switch(
                                checked = state.ajustes.avisosCitas,
                                onCheckedChange = { onAction(AjustesAction.CambiarAvisosCitas(it)) }
                            )
                        }
                    }
                }
            }

            // BOTÓN RESTABLECER
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    OutlinedButton(
                        onClick = { onAction(AjustesAction.RestablecerValores) }
                    ) {
                        Text(stringResource(Res.string.ajustes_restablecer))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}