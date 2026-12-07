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
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import dishmatch.shared.generated.resources.Res
import dishmatch.shared.generated.resources.ajustes_idioma
import dishmatch.shared.generated.resources.ajustes_modo_oscuro
import dishmatch.shared.generated.resources.ajustes_notif_matches
import dishmatch.shared.generated.resources.ajustes_notif_matches_desc
import dishmatch.shared.generated.resources.ajustes_recordatorios
import dishmatch.shared.generated.resources.ajustes_recordatorios_desc
import dishmatch.shared.generated.resources.ajustes_restablecer
import dishmatch.shared.generated.resources.ajustes_seccion_apariencia
import dishmatch.shared.generated.resources.ajustes_seccion_notificaciones
import dishmatch.shared.generated.resources.common_volver
import dishmatch.shared.generated.resources.ajustes_titulo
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
            // El botón arriba y el título debajo: asi el título nunca
            // se queda sin sitio ni se mete debajo del botón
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
                            SelectorIdioma(
                                actual = Idiomas.normalizar(state.ajustes.idioma),
                                onSeleccionar = { onAction(AjustesAction.CambiarIdioma(it)) }
                            )
                            /*val idiomaActual = Idiomas.normalizar(state.ajustes.idioma)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (codigo in Idiomas.soportados) {
                                    FilterChip(
                                        selected = idiomaActual == codigo,
                                        onClick = { onAction(AjustesAction.CambiarIdioma(codigo)) },
                                        label = { Text(codigo.uppercase()) }
                                    )
                                }
                            }*/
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorIdioma(
    actual: String,
    onSeleccionar: (String) -> Unit
) {
    // Estado puramente visual: si el menú está abierto o no.
    // Vive aquí porque a nadie más le importa (igual que el texto del login).
    var expandido by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { expandido = it },
        modifier = Modifier.width(150.dp)
    ) {
        OutlinedTextField(
            value = nombreIdioma(actual),
            onValueChange = {},          // no se puede escribir
            readOnly = true,
            singleLine = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            for (codigo in Idiomas.soportados) {
                DropdownMenuItem(
                    text = { Text(nombreIdioma(codigo)) },
                    onClick = {
                        onSeleccionar(codigo)
                        expandido = false
                    }
                )
            }
        }
    }
}

// Cada idioma se muestra con su propio nombre, sin traducir:
// así un usuario perdido en un idioma que no entiende sigue encontrando el suyo.
private fun nombreIdioma(codigo: String): String = when (codigo) {
    Idiomas.ES -> "Español"
    Idiomas.EN -> "English"
    Idiomas.IT -> "Italiano"
    else -> codigo.uppercase()
}