package com.pad.dishmatch.features.home.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pad.dishmatch.features.calendario.domain.model.Cita

import dishmatch.shared.generated.resources.Res
import dishmatch.shared.generated.resources.home_accesos_rapidos
import dishmatch.shared.generated.resources.home_ajustes
import dishmatch.shared.generated.resources.home_calendario
import dishmatch.shared.generated.resources.home_cita_con
import dishmatch.shared.generated.resources.home_cita_fecha
import dishmatch.shared.generated.resources.home_conocer_desc
import dishmatch.shared.generated.resources.home_conocer_titulo
import dishmatch.shared.generated.resources.home_mapa
import dishmatch.shared.generated.resources.home_mi_perfil
import dishmatch.shared.generated.resources.home_proximo_plan
import dishmatch.shared.generated.resources.home_restaurante_desc
import dishmatch.shared.generated.resources.home_restaurante_titulo
import dishmatch.shared.generated.resources.home_saludo
import dishmatch.shared.generated.resources.home_titulo
import dishmatch.shared.generated.resources.home_ver
import dishmatch.shared.generated.resources.ic_ajustes
import dishmatch.shared.generated.resources.ic_calendario
import dishmatch.shared.generated.resources.ic_mapa
import dishmatch.shared.generated.resources.ic_perfil
import dishmatch.shared.generated.resources.ic_personas
import dishmatch.shared.generated.resources.ic_restaurante
import dishmatch.shared.generated.resources.logo
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource


import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.widthIn
//nuevos imports para cambio entre android y ordenador

// 840 dp es el límite entre ventana mediana y expandida (diapositiva 31)
private val ANCHO_ESCRITORIO = 840.dp

@Composable
fun PaginaPrincipal(
    nombre: String = "",
    fotoPerfil: String? = null,
    proximaCita: Cita? = null,
    onIrCalendario: () -> Unit,
    onIrMapa: () -> Unit,
    onIrAjustes: () -> Unit,
    onIrPerfil: () -> Unit,
    onIrConocer: () -> Unit,
    onIrRestaurante: () -> Unit
) {
    //BoxWithConstraints da el ancho disponible de la ventana
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val esEscritorio = maxWidth >= ANCHO_ESCRITORIO

        if (esEscritorio) {
            //botones ajustes mapa otro en columna a la izquierda, resto a la derecha
            Row(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .width(220.dp)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TituloAccesos()
                    AccesosRapidos(
                        enColumna = true,
                        onIrCalendario = onIrCalendario,
                        onIrMapa = onIrMapa,
                        onIrAjustes = onIrAjustes
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    ContenidoPrincipal(
                        nombre = nombre,
                        fotoPerfil = fotoPerfil,
                        proximaCita = proximaCita,
                        onIrCalendario = onIrCalendario,
                        onIrPerfil = onIrPerfil,
                        onIrConocer = onIrConocer,
                        onIrRestaurante = onIrRestaurante
                    )
                }
            }
        } else {
            //android como antes
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                ContenidoPrincipal(
                    nombre = nombre,
                    fotoPerfil = fotoPerfil,
                    proximaCita = proximaCita,
                    onIrCalendario = onIrCalendario,
                    onIrPerfil = onIrPerfil,
                    onIrConocer = onIrConocer,
                    onIrRestaurante = onIrRestaurante
                )

                Spacer(modifier = Modifier.height(30.dp))
                TituloAccesos()
                Spacer(modifier = Modifier.height(12.dp))
                AccesosRapidos(
                    enColumna = false,
                    onIrCalendario = onIrCalendario,
                    onIrMapa = onIrMapa,
                    onIrAjustes = onIrAjustes
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

//cabecera, proxima cita y las dos acciones principales lo que esta a derecha en escritorio
@Composable
private fun ContenidoPrincipal(
    nombre: String,
    fotoPerfil: String?,
    proximaCita: Cita?,
    onIrCalendario: () -> Unit,
    onIrPerfil: () -> Unit,
    onIrConocer: () -> Unit,
    onIrRestaurante: () -> Unit
) {
    // Logotipo, nombre y acceso al perfil
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(Res.drawable.logo),
            contentDescription = "DishMatch",
            modifier = Modifier.height(40.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "DishMatch",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .clickable(onClick = onIrPerfil),
            contentAlignment = Alignment.Center
        ) {
            // Si el usuario ha elegido una foto de perfil, es ella la que
            // sale aquí; si no, el icono generico de siempre
            if (fotoPerfil != null) {
                Text(text = fotoPerfil, fontSize = 24.sp)
            } else {
                Image(
                    painter = painterResource(Res.drawable.ic_perfil),
                    contentDescription = stringResource(Res.string.home_mi_perfil),
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }

    // El nombre sale de la cuenta abierta. Si está vacío no se enseña el
    // saludo, para no escribir "¡Hola, !"
    if (nombre.isNotBlank()) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(Res.string.home_saludo, nombre),
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Spacer(modifier = Modifier.height(20.dp))

    // La cita la carga el ViewModel un instante despues de dibujarse la
    // pantalla, asi que la tarjeta no aparece de golpe: entra con un fundido
    // mientras se despliega, y se repliega igual cuando se cancela el plan
    AnimatedVisibility(
        visible = proximaCita != null,
        enter = fadeIn(tween(350)) + expandVertically(tween(350)),
        exit = fadeOut(tween(200)) + shrinkVertically(tween(200))
    ) {
        if (proximaCita != null) {
            TarjetaProximaCita(cita = proximaCita, onIrCalendario = onIrCalendario)
        }
    }

    Text(
        text = stringResource(Res.string.home_titulo),
        fontSize = 27.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(22.dp))

    //las dos acciones principales de la aplicacion
    AccionPrincipal(
        titulo = stringResource(Res.string.home_conocer_titulo),
        descripcion = stringResource(Res.string.home_conocer_desc),
        imagen = Res.drawable.ic_personas,
        onClick = onIrConocer
    )

    Spacer(modifier = Modifier.height(14.dp))

    AccionPrincipal(
        titulo = stringResource(Res.string.home_restaurante_titulo),
        descripcion = stringResource(Res.string.home_restaurante_desc),
        imagen = Res.drawable.ic_restaurante,
        onClick = onIrRestaurante
    )
}

/**
 * Tarjeta del próximo plan: día, hora, con quién y dónde.
 *
 * Está aparte para que AnimatedVisibility reciba un solo hijo y la pantalla
 * principal se siga leyendo de arriba abajo.
 */
@Composable
private fun TarjetaProximaCita(cita: Cita, onIrCalendario: () -> Unit) {
    Column {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onIrCalendario),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "📅", fontSize = 26.sp)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.home_proximo_plan),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(
                            Res.string.home_cita_fecha,
                            cita.diaMes,
                            cita.hora
                        ),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = stringResource(
                            Res.string.home_cita_con,
                            cita.personaNombre,
                            cita.restauranteNombre
                        ),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Text(
                    text = stringResource(Res.string.home_ver),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 14.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun TituloAccesos() {
    Text(
        text = stringResource(Res.string.home_accesos_rapidos),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

/** Calendario, Mapa y Ajustes: en fila en móvil, en columna en escritorio */
@Composable
private fun AccesosRapidos(
    enColumna: Boolean,
    onIrCalendario: () -> Unit,
    onIrMapa: () -> Unit,
    onIrAjustes: () -> Unit
) {
    val calendario = stringResource(Res.string.home_calendario)
    val mapa = stringResource(Res.string.home_mapa)
    val ajustes = stringResource(Res.string.home_ajustes)

    if (enColumna) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AccesoRapido(Modifier.fillMaxWidth(), calendario, Res.drawable.ic_calendario, onIrCalendario)
            AccesoRapido(Modifier.fillMaxWidth(), mapa, Res.drawable.ic_mapa, onIrMapa)
            AccesoRapido(Modifier.fillMaxWidth(), ajustes, Res.drawable.ic_ajustes, onIrAjustes)
        }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AccesoRapido(Modifier.weight(1f), calendario, Res.drawable.ic_calendario, onIrCalendario)
            AccesoRapido(Modifier.weight(1f), mapa, Res.drawable.ic_mapa, onIrMapa)
            AccesoRapido(Modifier.weight(1f), ajustes, Res.drawable.ic_ajustes, onIrAjustes)
        }
    }
}

/** Tarjeta grande: icono a la izquierda, titulo y explicacion a la derecha */
@Composable
private fun AccionPrincipal(
    titulo: String,
    descripcion: String,
    imagen: DrawableResource,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(imagen),
                contentDescription = null,
                modifier = Modifier.size(52.dp)
            )
            Spacer(modifier = Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = descripcion,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Tarjeta pequena de la fila de abajo */
@Composable
private fun AccesoRapido(
    modifier: Modifier = Modifier.Companion,
    titulo: String,
    imagen: DrawableResource,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(imagen),
                contentDescription = null,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = titulo,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}