package com.pad.dishmatch

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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

    /**
     * Desde Android 13 no basta con declarar POST_NOTIFICATIONS en el manifest:
     * hay que pedírselo al usuario. Si no se pide, las notificaciones salen
     * bloqueadas de fábrica y no aparece ninguna, aunque el código esté bien.
     */
    private val permisoNotificaciones =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            // Si lo deniega, la aplicación sigue funcionando igual: los planes
            // se guardan en el calendario, lo único que se pierde es el aviso
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        pedirPermisoDeNotificaciones()

        // Si la app estaba cerrada, el Intent de la notificación llega aquí
        toScreen = pantallaDesdeIntent(intent)

        setContent {
            App(
                appContainer = appContainer,
                toScreen = toScreen,
                // La parte de Android del recordatorio: el codigo de WorkManager
                // se queda aqui y el modulo compartido solo llama a esta funcion
                // El retraso lo calcula el módulo compartido a partir de la
                // fecha de la cita; aquí solo se programa el trabajo
                onProgramarRecordatorio = { titulo, mensaje, delaySegundos ->
                    Notification.scheduleNotification(
                        context = applicationContext,
                        title = titulo,
                        message = mensaje,
                        delaySeconds = delaySegundos,
                        toScreen = "calendario"
                    )
                },
                // Cuando App ya ha abierto la pantalla, lo limpiamos:
                // asi la siguiente notificacion vuelve a funcionar
                onPantallaAbierta = { toScreen = null }
            )
        }
    }

    /**
     * Aviso para que el usuario vuelva, programado al salir de la aplicación.
     *
     * Es el ejemplo del tema 10: la clase Notification se puede llamar desde
     * donde se quiera, y al cerrar la app es un momento que tiene sentido.
     * Es distinto del recordatorio de un plan concreto, que lo programa la
     * propia aplicación cuando el usuario confirma una quedada.
     */
    override fun onStop() {
        super.onStop()
        Notification.scheduleNotification(
            context = applicationContext,
            title = "DishMatch",
            message = "¿Ya sabes dónde comes hoy? ¡Vuelve a entrar!",
            delaySeconds = 5,
            toScreen = "principal"
        )
    }

    // Si la app ya estaba abierta, gracias a singleTop llega aquí
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        toScreen = pantallaDesdeIntent(intent)
    }

    private fun pantallaDesdeIntent(intent: Intent?): String? =
        intent?.getStringExtra(EXTRA_TO_SCREEN)

    private fun pedirPermisoDeNotificaciones() {
        // Antes de Android 13 el permiso se concedía al instalar la aplicación
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

        val yaConcedido = checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

        if (!yaConcedido) {
            permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
