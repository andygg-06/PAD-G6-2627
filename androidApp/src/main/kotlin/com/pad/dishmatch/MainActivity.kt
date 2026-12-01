package com.pad.dishmatch

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.pad.dishmatch.di.AppContainer
import com.pad.dishmatch.di.DefaultAppContainer
import com.pad.dishmatch.notifications.EXTRA_TO_SCREEN
import com.pad.dishmatch.notifications.Notification

class MainActivity : ComponentActivity() {

    // El contenedor se crea una sola vez por actividad y se le pasa a App:
    // de ahí cuelgan todos los repositorios y casos de uso de la aplicación
    private val appContainer: AppContainer = DefaultAppContainer()

    // Pantalla que hay que abrir cuando se entra desde una notificación
    private var toScreen by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Si la app estaba cerrada, el Intent de la notificación llega aquí
        toScreen = pantallaDesdeIntent(intent)

        setContent {
            App(
                appContainer = appContainer,
                toScreen = toScreen,
                // La parte de Android del recordatorio: el codigo de WorkManager
                // se queda aqui y el modulo compartido solo llama a esta funcion
                onProgramarRecordatorio = { titulo, mensaje ->
                    Notification.scheduleNotification(
                        context = applicationContext,
                        title = titulo,
                        message = mensaje,
                        delaySeconds = 10,
                        toScreen = "calendario"
                    )
                },
                // Cuando App ya ha abierto la pantalla, lo limpiamos:
                // asi la siguiente notificacion vuelve a funcionar
                onPantallaAbierta = { toScreen = null }
            )
        }
    }

    // Si la app ya estaba abierta, gracias a singleTop llega aquí
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        toScreen = pantallaDesdeIntent(intent)
    }

    private fun pantallaDesdeIntent(intent: Intent?): String? =
        intent?.getStringExtra(EXTRA_TO_SCREEN)
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
