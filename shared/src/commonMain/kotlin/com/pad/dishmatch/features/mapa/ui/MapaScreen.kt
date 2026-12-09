package com.pad.dishmatch.features.mapa.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pad.dishmatch.features.mapa.domain.model.TipoPunto
import com.pad.dishmatch.features.mapa.presentation.MapaAction
import com.pad.dishmatch.features.mapa.presentation.MapaState
import com.pad.dishmatch.features.mapa.presentation.MapaViewModel

import dishmatch.shared.generated.resources.Res
import dishmatch.shared.generated.resources.common_volver
import dishmatch.shared.generated.resources.mapa_distancia
import dishmatch.shared.generated.resources.mapa_lugares
import dishmatch.shared.generated.resources.mapa_subtitulo
import dishmatch.shared.generated.resources.mapa_tipo_cita
import dishmatch.shared.generated.resources.mapa_tipo_restaurante
import dishmatch.shared.generated.resources.mapa_titulo
import org.jetbrains.compose.resources.stringResource

/**
 * ScreenRoot: Conecta el ViewModel con la vista Compose pura
 */
@Composable
fun MapaScreenRoot(
    viewModel: MapaViewModel,
    onVolverClick: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    MapaScreen(
        state = state,
        onAction = viewModel::onAction,
        onVolverClick = onVolverClick
    )
}

/**
 * Vista pura del Mapa interactivo (basada en la Ilustración 5 del PDF de diseño)
 */
@Composable
fun MapaScreen(
    state: MapaState,
    onAction: (MapaAction) -> Unit,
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
                    text = stringResource(Res.string.mapa_titulo),
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(Res.string.mapa_subtitulo, state.filtroDistanciaMax),
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (state.isLoading) {
                item {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }

            // Filtros de distancia rápida
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Etiquetas cortas: las largas no caben en una fila
                    // y el chip se parte en tres lineas
                    FilterChip(
                        selected = state.filtroDistanciaMax == 2000,
                        onClick = { onAction(MapaAction.CambiarFiltroDistancia(2000)) },
                        label = { Text("< 2 km", maxLines = 1) }
                    )
                    FilterChip(
                        selected = state.filtroDistanciaMax == 700,
                        onClick = { onAction(MapaAction.CambiarFiltroDistancia(700)) },
                        label = { Text("< 700 m", maxLines = 1) }
                    )
                    FilterChip(
                        selected = state.filtroDistanciaMax == 400,
                        onClick = { onAction(MapaAction.CambiarFiltroDistancia(400)) },
                        label = { Text("< 400 m", maxLines = 1) }
                    )
                }
            }

            // Visor visual del mapa interactivo con zoom y arrastre
            item {
                var zoom by remember { mutableFloatStateOf(1f) }
                var panX by remember { mutableFloatStateOf(0f) }
                var panY by remember { mutableFloatStateOf(0f) }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1EFE7))
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    val limite = (kotlin.math.abs(zoom - 1f) * 0.5f).coerceAtLeast(0.20f)
                                    panX = (panX + dragAmount.x / w).coerceIn(-limite, limite)
                                    panY = (panY + dragAmount.y / h).coerceIn(-limite, limite)
                                }
                            }
                    ) {
                        val anchoMapa = maxWidth
                        val altoMapa = maxHeight

                        fun proyectarX(bias: Float): Float = (bias - 0.5f) * zoom + 0.5f + panX
                        fun proyectarY(bias: Float): Float = (bias - 0.5f) * zoom + 0.5f + panY

                        // Dibujo de fondo de cuadrícula de calles de Madrid
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Calles secundarias
                            listOf(0.2f, 0.35f, 0.65f, 0.8f).forEach { frac ->
                                val ySec = proyectarY(frac) * h
                                drawLine(
                                    color = Color(0xFFE7E2D8),
                                    start = Offset(0f, ySec),
                                    end = Offset(w, ySec),
                                    strokeWidth = 3f
                                )
                                val xSec = proyectarX(frac) * w
                                drawLine(
                                    color = Color(0xFFE7E2D8),
                                    start = Offset(xSec, 0f),
                                    end = Offset(xSec, h),
                                    strokeWidth = 3f
                                )
                            }

                            val yGranVia = proyectarY(0.5f) * h
                            val xFuencarral = proyectarX(0.45f) * w

                            // Calles principales (Gran Vía, Fuencarral, Alcalá)
                            drawLine(
                                color = Color(0xFFD5CFC0),
                                start = Offset(0f, yGranVia),
                                end = Offset(w, yGranVia),
                                strokeWidth = 8f
                            )
                            drawLine(
                                color = Color(0xFFD5CFC0),
                                start = Offset(xFuencarral, 0f),
                                end = Offset(xFuencarral, h),
                                strokeWidth = 8f
                            )
                            drawLine(
                                color = Color(0xFFE0DBD0),
                                start = Offset(proyectarX(0f) * w, proyectarY(0.25f) * h),
                                end = Offset(proyectarX(1f) * w, proyectarY(0.75f) * h),
                                strokeWidth = 5f
                            )
                        }

                        // Etiquetas de barrios de Madrid
                        Text(
                            text = "MALASAÑA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF9E998B),
                            modifier = Modifier.padding(start = 16.dp, top = 12.dp)
                        )
                        Text(
                            text = "CHUECA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF9E998B),
                            modifier = Modifier.align(Alignment.TopEnd).padding(end = 16.dp, top = 12.dp)
                        )
                        Text(
                            text = "SOL / CENTRO",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF9E998B),
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
                        )

                        // Pines distribuidos según coordenadas reales
                        state.puntos.forEach { punto ->
                            val esSeleccionado = punto.id == state.puntoSeleccionado?.id

                            val xBias = ((punto.longitud - (-3.715)) / (-3.695 - (-3.715)))
                                .toFloat()
                                .coerceIn(0.08f, 0.92f)
                            val yBias = (1.0 - (punto.latitud - 40.410) / (40.428 - 40.410))
                                .toFloat()
                                .coerceIn(0.12f, 0.85f)

                            val posX = anchoMapa * proyectarX(xBias) - 18.dp
                            val posY = altoMapa * proyectarY(yBias) - 18.dp

                            // Colores del tema, no fijos: asi el mapa
                            // combina con el resto de la aplicacion
                            val pinColor = if (punto.tipo == TipoPunto.RESTAURANTE) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.secondary
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .offset(x = posX, y = posY)
                                    .clickable { onAction(MapaAction.SeleccionarPunto(punto)) }
                            ) {
                                // Burbuja del pin
                                Box(
                                    modifier = Modifier
                                        .size(if (esSeleccionado) 40.dp else 30.dp)
                                        .clip(CircleShape)
                                        .background(pinColor)
                                        .border(
                                            width = if (esSeleccionado) 3.dp else 2.dp,
                                            color = Color.White,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (punto.tipo == TipoPunto.RESTAURANTE) "🍴" else "👥",
                                        fontSize = if (esSeleccionado) 18.sp else 13.sp
                                    )
                                }
                                // El nombre solo en el punto elegido: con todos
                                // a la vez las etiquetas se tapaban unas a otras
                                if (esSeleccionado) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.inverseSurface,
                                        shadowElevation = 2.dp
                                    ) {
                                        Text(
                                            text = punto.nombre,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.inverseOnSurface,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Controles de zoom (+ / -)
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                shadowElevation = 3.dp,
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable { zoom = (zoom + 0.4f).coerceAtMost(3.0f) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("+", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                shadowElevation = 3.dp,
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable { zoom = (zoom - 0.4f).coerceAtLeast(0.6f) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("−", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Tarjeta de información del punto seleccionado
            state.puntoSeleccionado?.let { seleccionado ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = seleccionado.nombre,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                SuggestionChip(
                                    onClick = { },
                                    label = { Text(if (seleccionado.tipo == TipoPunto.RESTAURANTE) stringResource(Res.string.mapa_tipo_restaurante) else stringResource(Res.string.mapa_tipo_cita)) }
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = seleccionado.descripcion, fontSize = 13.sp)

                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "📍 ${seleccionado.direccion}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text(text = "★ ${seleccionado.valoracion}  (${seleccionado.precio})", fontSize = 13.sp)
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            val minutosPie = (seleccionado.distanciaMetros / 80).coerceAtLeast(1)
                            Text(
                                text = stringResource(Res.string.mapa_distancia, seleccionado.distanciaMetros, minutosPie),
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Lista inferior de todos los lugares
            item {
                Text(
                    text = stringResource(Res.string.mapa_lugares, state.puntos.size),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.Gray
                )
            }

            items(state.puntos, key = { it.id }) { punto ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAction(MapaAction.SeleccionarPunto(punto)) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (punto.id == state.puntoSeleccionado?.id) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = punto.nombre, fontWeight = FontWeight.Bold)
                            Text(text = punto.direccion, fontSize = 12.sp, color = Color.Gray)
                        }
                        Text(
                            text = "${punto.distanciaMetros}m →",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
