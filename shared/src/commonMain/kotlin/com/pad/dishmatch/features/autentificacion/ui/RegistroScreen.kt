package com.pad.dishmatch.features.autentificacion.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pad.dishmatch.features.autentificacion.presentation.AuthAction
import com.pad.dishmatch.features.autentificacion.presentation.AuthState

import dishmatch.shared.generated.resources.Res
import dishmatch.shared.generated.resources.auth_correo
import dishmatch.shared.generated.resources.common_volver
import dishmatch.shared.generated.resources.registro_boton
import dishmatch.shared.generated.resources.registro_consentimiento
import dishmatch.shared.generated.resources.registro_creando
import dishmatch.shared.generated.resources.registro_nombre
import dishmatch.shared.generated.resources.registro_password
import dishmatch.shared.generated.resources.registro_repetir
import dishmatch.shared.generated.resources.registro_titulo

import org.jetbrains.compose.resources.stringResource

/**
 * Pantalla de registro.
 *
 * Las reglas de la cuenta —nombre, correo válido, longitud de la contraseña,
 * correo repetido— se han ido a RegistrarUseCase y llegan por state.error.
 *
 * Aquí se queda solo que las dos contraseñas coincidan, porque el campo de
 * repetir existe únicamente en esta pantalla: fuera de ella nadie sabe que hay
 * dos, y no tiene sentido mandarlo al dominio.
 */
@Composable
fun RegistroScreen(
    state: AuthState,
    onAction: (AuthAction) -> Unit,
    onVolverLogin: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var repetir by remember { mutableStateOf("") }
    var consentimiento by remember { mutableStateOf(false) }   // sin marcar por defecto
    var errorDelFormulario by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedButton(onClick = onVolverLogin) { Text(stringResource(Res.string.common_volver)) }
        Text(stringResource(Res.string.registro_titulo), fontSize = 24.sp, fontWeight = FontWeight.Bold)

        OutlinedTextField(nombre, { nombre = it }, label = { Text(stringResource(Res.string.registro_nombre)) },
            singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(email, { email = it }, label = { Text(stringResource(Res.string.auth_correo)) },
            singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(password, { password = it }, label = { Text(stringResource(Res.string.registro_password)) },
            singleLine = true, visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(repetir, { repetir = it }, label = { Text(stringResource(Res.string.registro_repetir)) },
            singleLine = true, visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth())

        // Consentimiento explícito, separado y opcional (RGPD art. 9.2.a)
        Row(
            Modifier.fillMaxWidth().clickable { consentimiento = !consentimiento },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = consentimiento, onCheckedChange = { consentimiento = it })
            Text(stringResource(Res.string.registro_consentimiento),
                fontSize = 13.sp
            )
        }

        (errorDelFormulario ?: state.error)?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = {
                if (password != repetir) {
                    errorDelFormulario = "Las contraseñas no coinciden" // cambiar a stringResources
                } else {
                    errorDelFormulario = null
                    onAction(
                        AuthAction.Registrar(
                            nombre = nombre.trim(),
                            email = email,
                            password = password,
                            consentimientoSalud = consentimiento
                        )
                    )
                }
            },
            enabled = !state.cargando,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text(if (state.cargando) stringResource(Res.string.registro_creando) else stringResource(Res.string.registro_boton))
        }
    }
}
