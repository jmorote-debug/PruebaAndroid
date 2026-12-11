package com.example.pfa.ui.pantallas

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.pfa.utilidades.mostrarNotificacionMeme

@Composable
fun VentanaDeAjustes() {
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            mostrarNotificacionMeme(
                contexto = context,
                titulo = "¡Permiso concedido!",
                mensaje = "Las notificaciones de MemeZone están activadas."
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Ajustes",
            style = MaterialTheme.typography.headlineMedium
        )

        // Ejemplo de botón para probar la notificación
        Button(
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val permisoConcedido = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED

                    if (permisoConcedido) {
                        mostrarNotificacionMeme(
                            contexto = context,
                            titulo = "¡Meme publicado!",
                            mensaje = "Tu meme ya está visible en el feed de MemeZone."
                        )
                    } else {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                } else {

                    mostrarNotificacionMeme(
                        contexto = context,
                        titulo = "¡Meme publicado!",
                        mensaje = "Tu meme ya está visible en el feed de MemeZone."
                    )
                }
            }
        ) {
            Text(text = "Probar notificación")
        }
    }
}