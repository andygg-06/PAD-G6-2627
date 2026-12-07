package com.pad.dishmatch.features.miperfil.ui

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pad.dishmatch.features.miperfil.presentation.PerfilAction
import com.pad.dishmatch.features.miperfil.presentation.PerfilState
import com.pad.dishmatch.features.miperfil.presentation.PerfilViewModel
import com.pad.dishmatch.features.miperfil.domain.model.AdjPersonas
import com.pad.dishmatch.features.restaurantes.domain.model.AdjPlato
import com.pad.dishmatch.features.restaurantes.domain.model.AdjRestaurante
import dishmatch.shared.generated.resources.Res
import dishmatch.shared.generated.resources.perfil_nombre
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

// ScreenRoot: conecta el ViewModel con la pantalla y gestiona la navegación
@Composable
fun PerfilScreenRoot(
    viewModel: PerfilViewModel,
    onVolverClick: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    PerfilScreen(
        state = state,
        onAction = { action ->
            when (action) {
                is PerfilAction.Volver -> onVolverClick()
                is PerfilAction.CerrarSesion -> onCerrarSesion()
                is PerfilAction.Guardar -> { viewModel.onAction(action); onVolverClick() }
                else -> viewModel.onAction(action)
            }
        }
    )
}

//screen: solo lee el state y emite acciones, sin ningún mutableStateOf
@Composable
fun PerfilScreen(
    state: PerfilState,
    onAction: (PerfilAction) -> Unit
) {
    val perfil = state.perfil

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedButton(onClick = { onAction(PerfilAction.Volver) }) {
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
            value = perfil.nombre,
            onValueChange = { onAction(PerfilAction.CambiarNombre(it)) },
            label = { Text(text=stringResource(Res.string.perfil_nombre)

            ) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = perfil.biografia,
            onValueChange = { if (it.length <= MAX_BIO) onAction(PerfilAction.CambiarBiografia(it)) },
            supportingText = {
                Text(
                    "${perfil.biografia.length}/$MAX_BIO",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
            },
            label = { Text(stringResource(Res.string.perfil_biografia)) },
            placeholder = { Text(stringResource(Res.string.perfil_biografia_hint)) },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        Seccion(stringResource(Res.string.perfil_seccion_dieta)) {
            for (opcion in AdjPlato.entries) {
                FilaOpcion(stringResource(opcion.adj), opcion in perfil.dieta) {
                    onAction(PerfilAction.AlternarDieta(opcion))
                }
            }
        }

        Seccion(stringResource(Res.string.perfil_seccion_eres)) {
            for (opcion in AdjPersonas.entries) {
                FilaOpcion(stringResource(opcion.adj), opcion in perfil.personalidad) {
                    onAction(PerfilAction.AlternarPersonalidad(opcion))
                }
            }
        }

        Seccion(stringResource(Res.string.perfil_seccion_buscas)) {
            for (opcion in AdjPersonas.entries) {
                FilaOpcion(stringResource(opcion.adj), opcion in perfil.busco) {
                    onAction(PerfilAction.AlternarBusco(opcion))
                }
            }
        }

        Seccion(stringResource(Res.string.perfil_seccion_restaurantes)) {
            for (opcion in AdjRestaurante.entries) {
                FilaOpcion(stringResource(opcion.adj), opcion in perfil.estilosRestaurante) {
                    onAction(PerfilAction.AlternarEstilo(opcion))
                }
            }
        }

        Button(
            onClick = { onAction(PerfilAction.Guardar) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(stringResource(Res.string.common_guardar))
        }

        TextButton(
            onClick = { onAction(PerfilAction.Volver) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(Res.string.common_cancelar))
        }

        HorizontalDivider()

        TextButton(
            onClick = { onAction(PerfilAction.CerrarSesion) },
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

/**titulo de seccion y las casillas agrupadas dentro de una tarjeta */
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

/**una casilla: se puede pulsar toda la fila, no solo el cuadradito*/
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
