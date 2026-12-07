package com.pad.dishmatch.features.miperfil.presentation

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pad.dishmatch.features.miperfil.domain.model.AdjPersonas
import com.pad.dishmatch.features.restaurantes.domain.model.AdjPlato
import com.pad.dishmatch.features.restaurantes.domain.model.AdjRestaurante
import com.pad.dishmatch.features.miperfil.domain.model.Perfil

import dishmatch.shared.generated.resources.Res
import dishmatch.shared.generated.resources.common_cancelar
import dishmatch.shared.generated.resources.common_guardar
import dishmatch.shared.generated.resources.common_volver
import dishmatch.shared.generated.resources.perfil_biografia
import dishmatch.shared.generated.resources.perfil_biografia_hint
import dishmatch.shared.generated.resources.perfil_cerrar_sesion
import dishmatch.shared.generated.resources.perfil_seccion_basicos
import dishmatch.shared.generated.resources.perfil_seccion_buscas
import dishmatch.shared.generated.resources.perfil_seccion_dieta
import dishmatch.shared.generated.resources.perfil_seccion_eres
import dishmatch.shared.generated.resources.perfil_seccion_restaurantes
import dishmatch.shared.generated.resources.perfil_subtitulo
import dishmatch.shared.generated.resources.perfil_titulo
import org.jetbrains.compose.resources.stringResource

private const val MAX_BIO = 200

@Composable
fun PerfilScreen(
    perfil: Perfil,
    onGuardar: (Perfil) -> Unit,
    onVolverClick: () -> Unit,
    onCerrarSesion: () -> Unit = {}
) {

    //un único estado con todos los datos de perfil
    // Se edita una copia y solo se guarda al pulsar el boton guardar
    //asi solo un mutable state of
    var borrador by remember { mutableStateOf(perfil) }


    // Sin horizontalAlignment: todo alineado a la izquierda.
    // Centrando cada fila, cada casilla quedaba a una sangria distinta.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedButton(onClick = onVolverClick) {
            Text(stringResource(Res.string.common_volver))
        }

        Text(
            text = stringResource(Res.string.perfil_titulo),
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp
        )

        Text(
            text = stringResource(Res.string.perfil_subtitulo),
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        TituloSeccion(stringResource(Res.string.perfil_seccion_basicos))

        OutlinedTextField(
            //se actualiza con copy creando nuevo perfil
            value = borrador.nombre,
            onValueChange = { borrador = borrador.copy(nombre = it) },
            label = { Text("Nombre") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = borrador.biografia,
            onValueChange = { if (it.length <= MAX_BIO) borrador = borrador.copy(biografia = it) },
            supportingText = { Text("${borrador.biografia.length}/$MAX_BIO",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End) },
            label = { Text(stringResource(Res.string.perfil_biografia)) },
            placeholder = { Text(stringResource(Res.string.perfil_biografia_hint)) },

            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        Seccion(stringResource(Res.string.perfil_seccion_dieta)) {
            for (opcion in AdjPlato.entries) {
                FilaOpcion(stringResource(opcion.adj), opcion in borrador.dieta) { marcada ->
                    borrador = borrador.copy(
                        dieta = if (marcada) borrador.dieta + opcion else borrador.dieta - opcion
                    )
                }
            }
        }

        Seccion(stringResource(Res.string.perfil_seccion_eres)) {
            for (opcion in AdjPersonas.entries) {
                FilaOpcion(stringResource(opcion.adj), opcion in borrador.personalidad) { marcada ->
                    borrador = borrador.copy(
                        personalidad = if (marcada) borrador.personalidad + opcion else borrador.personalidad - opcion
                    )
                }
            }
        }

        Seccion(stringResource(Res.string.perfil_seccion_buscas)) {
            for (opcion in AdjPersonas.entries) {
                FilaOpcion(stringResource(opcion.adj), opcion in borrador.busco) { marcada ->
                    borrador = borrador.copy(
                        busco = if (marcada) borrador.busco + opcion else borrador.busco - opcion
                    )
                }
            }
        }

        Seccion(stringResource(Res.string.perfil_seccion_restaurantes)) {
            for (opcion in AdjRestaurante.entries) {
                FilaOpcion(stringResource(opcion.adj), opcion in borrador.estilosRestaurante) { marcada ->
                    borrador = borrador.copy(
                        estilosRestaurante = if (marcada) borrador.estilosRestaurante + opcion
                        else borrador.estilosRestaurante - opcion
                    )
                }
            }
        }

        Button(
            //mucho mas corto ahora sin actualizar cada
            //parametro por separado
            onClick = { onGuardar(borrador);
                onVolverClick() },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(stringResource(Res.string.common_guardar))
        }

        TextButton(
            onClick = onVolverClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(Res.string.common_cancelar))
        }

        HorizontalDivider()

        TextButton(
            onClick = onCerrarSesion,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(Res.string.perfil_cerrar_sesion),
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun TituloSeccion(titulo: String) {
    Text(
        text = titulo,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

/** Titulo de seccion y las casillas agrupadas dentro de una tarjeta */
@Composable
private fun Seccion(titulo: String, contenido: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        TituloSeccion(titulo)
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp, horizontal = 6.dp)) {
                contenido()
            }
        }
    }
}

/** Una casilla: se puede pulsar toda la fila, no solo el cuadradito */
@Composable
private fun FilaOpcion(
    texto: String,
    marcada: Boolean,
    onCambiar: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCambiar(!marcada) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = marcada,
            onCheckedChange = onCambiar
        )
        Text(text = texto)
    }
}
