package com.pad.dishmatch.features.restaurantes.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pad.dishmatch.features.restaurantes.domain.model.AdjPlato
import com.pad.dishmatch.features.restaurantes.domain.model.AdjRestaurante
import com.pad.dishmatch.features.restaurantes.domain.model.Plato
import com.pad.dishmatch.features.restaurantes.domain.model.Restaurante

import dishmatch.shared.generated.resources.Res
import dishmatch.shared.generated.resources.common_cancelar
import dishmatch.shared.generated.resources.common_volver
import dishmatch.shared.generated.resources.crear_anadir_plato
import dishmatch.shared.generated.resources.crear_carta
import dishmatch.shared.generated.resources.crear_datos_local
import dishmatch.shared.generated.resources.crear_dietas_plato
import dishmatch.shared.generated.resources.crear_editar_plato
import dishmatch.shared.generated.resources.crear_estilo
import dishmatch.shared.generated.resources.crear_guardar_cambios
import dishmatch.shared.generated.resources.crear_guardar_restaurante
import dishmatch.shared.generated.resources.crear_nombre_plato
import dishmatch.shared.generated.resources.crear_nombre_restaurante
import dishmatch.shared.generated.resources.crear_platos_anadidos
import dishmatch.shared.generated.resources.crear_precio_max
import dishmatch.shared.generated.resources.crear_precio_min
import dishmatch.shared.generated.resources.crear_precio_plato
import dishmatch.shared.generated.resources.crear_titulo
import dishmatch.shared.generated.resources.crear_ubicacion
import org.jetbrains.compose.resources.stringResource

// Pantalla con formulario para dar de alta un restaurante nuevo y su carta de platos
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CrearRestauranteScreen(
    onVolverClick: () -> Unit,
    onGuardarRestaurante: (Restaurante) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var ubicacion by remember { mutableStateOf("") }
    var precioMin by remember { mutableStateOf("10") }
    var precioMax by remember { mutableStateOf("25") }
    var estilosSeleccionados by remember { mutableStateOf(setOf<AdjRestaurante>()) }

    // Estado temporal del plato que se está creando o editando
    var cartaPlatos by remember { mutableStateOf(listOf<Plato>()) }
    var nombrePlato by remember { mutableStateOf("") }
    var precioPlato by remember { mutableStateOf("") }
    var etiquetasPlato by remember { mutableStateOf(setOf<AdjPlato>()) }

    var indiceEnEdicion by remember { mutableStateOf<Int?>(null) }

    var mensajeError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedButton(onClick = onVolverClick) {
            Text(stringResource(Res.string.common_volver))
        }

        Text(
            text = stringResource(Res.string.crear_titulo),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        
        // Bloque 1: datos básicos del restaurante (nombre, ubicación, precios y estilos)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(Res.string.crear_datos_local),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it; mensajeError = null },
                    label = { Text(stringResource(Res.string.crear_nombre_restaurante)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = ubicacion,
                    onValueChange = { ubicacion = it; mensajeError = null },
                    label = { Text(stringResource(Res.string.crear_ubicacion)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = precioMin,
                        onValueChange = { precioMin = it },
                        label = { Text(stringResource(Res.string.crear_precio_min)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = precioMax,
                        onValueChange = { precioMax = it },
                        label = { Text(stringResource(Res.string.crear_precio_max)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = stringResource(Res.string.crear_estilo),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (estilo in AdjRestaurante.entries) {
                        val activo = estilo in estilosSeleccionados
                        FilterChip(
                            selected = activo,
                            onClick = {
                                estilosSeleccionados = if (activo) {
                                    estilosSeleccionados - estilo
                                } else {
                                    estilosSeleccionados + estilo
                                }
                            },
                            label = { Text(stringResource(estilo.adj)) }
                        )
                    }
                }
            }
        }

        // Bloque 2: formulario para añadir o editar platos de la carta
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (indiceEnEdicion != null) stringResource(Res.string.crear_editar_plato) else stringResource(Res.string.crear_carta),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (indiceEnEdicion != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = nombrePlato,
                        onValueChange = { nombrePlato = it },
                        label = { Text(stringResource(Res.string.crear_nombre_plato)) },
                        singleLine = true,
                        modifier = Modifier.weight(2f)
                    )
                    OutlinedTextField(
                        value = precioPlato,
                        onValueChange = { precioPlato = it },
                        label = { Text(stringResource(Res.string.crear_precio_plato)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = stringResource(Res.string.crear_dietas_plato),
                    style = MaterialTheme.typography.bodySmall
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (etiqueta in AdjPlato.entries) {
                        val seleccionada = etiqueta in etiquetasPlato
                        FilterChip(
                            selected = seleccionada,
                            onClick = {
                                etiquetasPlato = if (seleccionada) {
                                    etiquetasPlato - etiqueta
                                } else {
                                    etiquetasPlato + etiqueta
                                }
                            },
                            label = { Text(stringResource(etiqueta.adj)) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (nombrePlato.isNotBlank()) {
                                val precio = precioPlato.toIntOrNull() ?: 8
                                val platoActualizado = Plato(
                                    nom = nombrePlato.trim(),
                                    precio = precio,
                                    tipo = etiquetasPlato.toTypedArray()
                                )
                                val idx = indiceEnEdicion
                                if (idx != null && idx in cartaPlatos.indices) {
                                    // Actualizar el plato existente
                                    cartaPlatos = cartaPlatos.toMutableList().also { it[idx] = platoActualizado }
                                    indiceEnEdicion = null
                                } else {
                                    // Añadir un plato nuevo
                                    cartaPlatos = cartaPlatos + platoActualizado
                                }
                                nombrePlato = ""
                                precioPlato = ""
                                etiquetasPlato = emptySet()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (indiceEnEdicion != null) stringResource(Res.string.crear_guardar_cambios) else stringResource(Res.string.crear_anadir_plato))
                    }

                    if (indiceEnEdicion != null) {
                        OutlinedButton(onClick = {
                            indiceEnEdicion = null
                            nombrePlato = ""
                            precioPlato = ""
                            etiquetasPlato = emptySet()
                        }) {
                            Text(stringResource(Res.string.common_cancelar))
                        }
                    }
                }

                // Lista de platos añadidos con botones para editar o borrar cada uno
                if (cartaPlatos.isNotEmpty()) {
                    Text(
                        text = stringResource(Res.string.crear_platos_anadidos,cartaPlatos.size),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    cartaPlatos.forEachIndexed { index, plato ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(plato.nom, fontWeight = FontWeight.Medium)
                                if (plato.tipo.isNotEmpty()) {
                                    Text(
                                        text = plato.tipo.map {stringResource(it.adj) }.joinToString(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text("${plato.precio} €", fontWeight = FontWeight.Bold)
                            
                            // Editar
                            TextButton(onClick = {
                                indiceEnEdicion = index
                                nombrePlato = plato.nom
                                precioPlato = plato.precio.toString()
                                etiquetasPlato = plato.tipo.toSet()
                            }) {
                                Text("✏️")
                            }

                            // Eliminar
                            TextButton(onClick = {
                                if (indiceEnEdicion == index) {
                                    indiceEnEdicion = null
                                    nombrePlato = ""
                                    precioPlato = ""
                                    etiquetasPlato = emptySet()
                                }
                                cartaPlatos = cartaPlatos.filterIndexed { i, _ -> i != index }
                            }) {
                                Text("🗑️")
                            }
                        }
                    }
                }
            }
        }

        if (mensajeError != null) {
            Text(
                text = mensajeError!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Validación básica y guardado del restaurante en el repositorio
        Button(
            onClick = {
                val min = precioMin.toIntOrNull() ?: 10
                val max = precioMax.toIntOrNull() ?: 25
                if (nombre.isBlank() || ubicacion.isBlank()) {
                    mensajeError = "Por favor, introduce el nombre y la ubicación del restaurante."
                } else if (min > max) {
                    mensajeError = "El precio mínimo no puede ser mayor que el precio máximo."
                } else if (cartaPlatos.isEmpty()) {
                    mensajeError = "Añade al menos un plato a la carta del restaurante."
                } else {
                    val nuevoRestaurante = Restaurante(
                        nom = nombre.trim(),
                        ubicacion = ubicacion.trim(),
                        precioMin = min,
                        precioMax = max,
                        estilosRestaurante = estilosSeleccionados.toTypedArray(),
                        carta = cartaPlatos.toTypedArray()
                    )
                    onGuardarRestaurante(nuevoRestaurante)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(Res.string.crear_guardar_restaurante))
        }
    }
}
