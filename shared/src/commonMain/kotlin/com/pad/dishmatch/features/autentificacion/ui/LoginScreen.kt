package com.pad.dishmatch.features.autentificacion.ui

import androidx.compose.foundation.Image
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
import dishmatch.shared.generated.resources.logo
import org.jetbrains.compose.resources.painterResource

/**
 * Pantalla de inicio de sesión.
 *
 * El error ya no lo guarda ella: antes la lambda onLogin devolvía el mensaje
 * de vuelta, lo que solo funcionaba porque entrar era una operación inmediata.
 * Ahora entrar escribe en disco fuera del hilo principal, así que el resultado
 * llega por el estado.
 *
 * Lo que sí se queda aquí es lo que el usuario está escribiendo. Mandar una
 * acción por cada tecla no aporta nada: el correo y la contraseña solo le
 * importan a nadie más cuando se pulsa Entrar.
 */
@Composable
fun LoginScreen(
    state: AuthState,
    onAction: (AuthAction) -> Unit,
    onIrRegistro: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(Res.drawable.logo),
            contentDescription = "DishMatch",
            modifier = Modifier.height(110.dp)
        )
        Text("DishMatch", fontSize = 32.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary)
        Text("Inicia sesión", fontSize = 20.sp)

        OutlinedTextField(email, { email = it }, label = { Text("Correo") },
            singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(password, { password = it }, label = { Text("Contraseña") },
            singleLine = true, visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth())

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Button(
            onClick = { onAction(AuthAction.IniciarSesion(email, password)) },
            enabled = !state.cargando,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text(if (state.cargando) "Entrando…" else "Entrar")
        }

        TextButton(onClick = onIrRegistro, modifier = Modifier.fillMaxWidth()) {
            Text("¿No tienes cuenta? Regístrate")
        }
    }
}
