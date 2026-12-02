package com.pad.dishmatch.features.calendario.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pad.dishmatch.core.fecha.Fechas
import com.pad.dishmatch.features.calendario.presentation.CalendarioAction
import com.pad.dishmatch.features.calendario.presentation.CalendarioState
import com.pad.dishmatch.features.calendario.presentation.CalendarioViewModel

// ---------------- Helpers de Calendario puro (Multiplataforma sin dependencias) ----------------

private fun esBisiesto(anio: Int): Boolean =
    (anio % 4 == 0 && anio % 100 != 0) || (anio % 400 == 0)

private fun diasEnMes(mes: Int, anio: Int): Int = when (mes) {
    2 -> if (esBisiesto(anio)) 29 else 28
    4, 6, 9, 11 -> 30
    else -> 31
}

// Devuelve el día de la semana del día 1 del mes
private fun diaSemanaPrimerDia(mes: Int, anio: Int): Int {
    val t = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)
    var y = anio
    if (mes < 3) y -= 1
    val domingoIndex = (y + y / 4 - y / 100 + y / 400 + t[mes - 1] + 1) % 7
    return if (domingoIndex == 0) 6 else domingoIndex - 1
}

// ---------------- Screen Root y Composable Principal ----------------

@Composable
fun CalendarioScreenRoot(
    viewModel: CalendarioViewModel,
    onVolverClick: () -> Unit,
    textoPlanPendiente: String? = null,
    onGuardarPlan: (dia: Int, mes: Int, anio: Int, hora: String) -> Unit = { _, _, _, _ -> }
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.refrescar() }

    CalendarioScreen(
        state = state,
        onAction = viewModel::onAction,
        onVolverClick = onVolverClick,
        textoPlanPendiente = textoPlanPendiente,
        onGuardarPlan = onGuardarPlan
    )
}

@Composable
fun CalendarioScreen(
    state: CalendarioState,
    onAction: (CalendarioAction) -> Unit,
    onVolverClick: () -> Unit,
    textoPlanPendiente: String? = null,
    onGuardarPlan: (dia: Int, mes: Int, anio: Int, hora: String) -> Unit = { _, _, _, _ -> }
) {
    var hora by remember { mutableStateOf("21:00") }

    // Fecha real del dispositivo. Antes eran tres números fijos, así que la
    // aplicación creía que siempre era el 29 de noviembre de 2026
    val hoy = remember { Fechas.hoy() }
    val hoyDia = hoy.dayOfMonth
    val hoyMes = hoy.monthNumber
    val hoyAnio = hoy.year

    // Mes y año del dispositivo
    var mesVisualizado by remember { mutableStateOf(hoyMes) }
    var anioVisualizado by remember { mutableStateOf(hoyAnio) }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp)
            ) {
                OutlinedButton(onClick = onVolverClick) {
                    Text("← Volver")
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Tu calendario de citas",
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
            // Plan programado
            if (textoPlanPendiente != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "ELIGE EL DÍA Y LA HORA",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = textoPlanPendiente,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Toca un día futuro en el calendario y selecciona la hora.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = hora == "14:00",
                                    onClick = { hora = "14:00" },
                                    label = { Text("Comida · 14:00") }
                                )
                                FilterChip(
                                    selected = hora == "21:00",
                                    onClick = { hora = "21:00" },
                                    label = { Text("Cena · 21:00") }
                                )
                            }
                            // El mismo criterio que aplica el caso de uso al
                            // guardar, pero aquí solo sirve para no ofrecer un
                            // botón que iba a fallar. El calendario ya impide
                            // elegir un día pasado; esto cubre el caso que se
                            // escapaba: hoy mismo, a una hora que ya ha pasado
                            val momentoElegido = Fechas.instanteDe(
                                anioVisualizado, mesVisualizado, state.diaSeleccionado, hora
                            )
                            val citaEnElPasado =
                                momentoElegido == null || momentoElegido <= Fechas.ahora()

                            Button(
                                onClick = { onGuardarPlan(state.diaSeleccionado, mesVisualizado, anioVisualizado, hora) },
                                enabled = !citaEnElPasado,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (citaEnElPasado) "Esa hora ya ha pasado"
                                    else "Guardar el día ${state.diaSeleccionado} a las $hora"
                                )
                            }

                            // Sin esto los fallos del caso de uso no se ven: el
                            // usuario pulsa Guardar y no ocurre nada, por
                            // ejemplo cuando ya tenía guardado ese mismo plan
                            state.error?.let { mensaje ->
                                Text(
                                    text = mensaje,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // Tarjeta del calendario
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Flechas de navegación
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = {
                                if (mesVisualizado == 1) {
                                    mesVisualizado = 12
                                    anioVisualizado -= 1
                                } else {
                                    mesVisualizado -= 1
                                }
                            }) {
                                Text("◀", fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                            }

                            Text(
                                text = "${Fechas.nombreDelMes(mesVisualizado).uppercase()} $anioVisualizado",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )

                            IconButton(onClick = {
                                if (mesVisualizado == 12) {
                                    mesVisualizado = 1
                                    anioVisualizado += 1
                                } else {
                                    mesVisualizado += 1
                                }
                            }) {
                                Text("▶", fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Días de la semana
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            listOf("L", "M", "X", "J", "V", "S", "D").forEach { diaSemana ->
                                Text(
                                    text = diaSemana,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.Gray,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Cuadrícula
                        val totalDias = diasEnMes(mesVisualizado, anioVisualizado)
                        val offsetInicio = diaSemanaPrimerDia(mesVisualizado, anioVisualizado)
                        val totalCeldas = offsetInicio + totalDias
                        val numSemanas = (totalCeldas + 6) / 7
                        // Solo los días del mes que se está mirando, no los de cualquier mes
                        val diasConCita = state.todasLasCitas
                            .filter { it.mes == mesVisualizado && it.anio == anioVisualizado }
                            .map { it.diaMes }
                            .toSet()

                        for (semana in 0 until numSemanas) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                for (col in 0..6) {
                                    val celdaIndex = semana * 7 + col
                                    val dia = celdaIndex - offsetInicio + 1

                                    if (dia in 1..totalDias) {
                                        val esHoy = (dia == hoyDia && mesVisualizado == hoyMes && anioVisualizado == hoyAnio)
                                        val esPasado = (anioVisualizado < hoyAnio) ||
                                            (anioVisualizado == hoyAnio && mesVisualizado < hoyMes) ||
                                            (anioVisualizado == hoyAnio && mesVisualizado == hoyMes && dia < hoyDia)

                                        val tieneCita = diasConCita.contains(dia)
                                        val esSeleccionado = (dia == state.diaSeleccionado)

                                        val bgColor = when {
                                            esSeleccionado -> MaterialTheme.colorScheme.primary
                                            tieneCita -> MaterialTheme.colorScheme.primaryContainer
                                            else -> Color.Transparent
                                        }

                                        val textColor = when {
                                            esSeleccionado -> MaterialTheme.colorScheme.onPrimary
                                            tieneCita -> MaterialTheme.colorScheme.onPrimaryContainer
                                            esPasado -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }

                                        val modifierBase = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(bgColor)

                                        val modifierFinal = if (esHoy && !esSeleccionado) {
                                            modifierBase.border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                        } else {
                                            modifierBase
                                        }

                                        Box(
                                            modifier = modifierFinal.clickable(
                                                enabled = !(textoPlanPendiente != null && esPasado)
                                            ) {
                                                onAction(CalendarioAction.SeleccionarDia(dia))
                                            },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = dia.toString(),
                                                color = textColor,
                                                fontSize = 13.sp,
                                                fontWeight = if (tieneCita || esSeleccionado || esHoy) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.size(36.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Citas destacadas
            item {
                Text(
                    text = "CITAS DESTACADAS (DÍA ${state.diaSeleccionado})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            if (state.citasDelDia.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Text(
                            text = "No tienes citas programadas para el día ${state.diaSeleccionado}.\n¡Selecciona un día en el calendario para ver o agendar tus quedadas!",
                            modifier = Modifier.padding(16.dp),
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(state.citasDelDia, key = { it.id }) { cita ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "CITA CON: ${cita.personaNombre.uppercase()}",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 15.sp
                                )
                                SuggestionChip(
                                    onClick = { },
                                    label = { Text(cita.estado) }
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "📍 DONDE: ${cita.restauranteNombre}",
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "    ${cita.ubicacion}",
                                color = Color.Gray,
                                fontSize = 13.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "🕒 CUANDO: ${cita.fecha}, a las ${cita.hora}h",
                                fontSize = 14.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                OutlinedButton(
                                    onClick = { onAction(CalendarioAction.CancelarCita(cita.id)) }
                                ) {
                                    Text("Cancelar cita", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            // Lista de todas las citas del usuario
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "TODAS TUS PRÓXIMAS CITAS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.Gray
                )
            }

            items(state.todasLasCitas, key = { "todas_${it.id}" }) { cita ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .clickable { onAction(CalendarioAction.SeleccionarDia(cita.diaMes)) }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Cita con ${cita.personaNombre}", fontWeight = FontWeight.SemiBold)
                        Text(text = "${cita.restauranteNombre} • ${cita.fecha}", fontSize = 12.sp, color = Color.Gray)
                    }
                    Text(text = "Día ${cita.diaMes} →", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
