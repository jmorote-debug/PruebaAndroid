package com.example.pfa.ui.pantallas

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil3.compose.AsyncImage
import com.example.pfa.di.AppModule
import com.example.pfa.ui.viewmodel.CreateMemeViewModel
import com.example.pfa.utilidades.mostrarNotificacionMeme

@Composable
fun CreateMemeScreen(onBack: () -> Unit, onPublished: () -> Unit,
                     viewModel: CreateMemeViewModel = viewModel(factory = viewModelFactory {
                         initializer { CreateMemeViewModel(AppModule.provideMemeRepository()) }
                     })) {
    val context = LocalContext.current
    val title by viewModel.title.collectAsState()
    val category by viewModel.category.collectAsState()
    val photo by viewModel.photo.collectAsState()
    val uri by viewModel.uri.collectAsState()
    val uploading by viewModel.uploading.collectAsState()
    val published by viewModel.published.collectAsState()
    val error by viewModel.error.collectAsState()
    var expanded by remember { mutableStateOf(false) }

    // Tema 3.3, páginas 23-25: cámara sin librerías externas, Bitmap y launcher.
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) viewModel.setPhoto(bitmap)
    }
    fun openCamera() {
        try { cameraLauncher.launch(null) }
        catch (e: Exception) { viewModel.showError("No se pudo abrir la cámara") }
    }
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) openCamera()
        else viewModel.showError("Permiso de cámara denegado. Puedes usar la galería.")
    }
    // La galería solo concede acceso a la imagen elegida.
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { selected ->
        if (selected != null) {
            // Si el proveedor lo permite, conservamos el permiso de lectura.
            try {
                context.contentResolver.takePersistableUriPermission(selected, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) { /* El permiso temporal sigue disponible. */ }
            viewModel.setUri(selected)
        }
    }
    BackHandler(enabled = uploading) { }
    LaunchedEffect(published) {
        if (published) {
            viewModel.consumePublished()
            if (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context,
                    Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                runCatching { mostrarNotificacionMeme(context, "¡Meme publicado!", "Tu meme ya está visible en MemeZone.") }
            }
            onPublished()
        }
    }

    Scaffold { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = onBack, enabled = !uploading) { Text("← Volver") }
            Text("Crear meme", style = MaterialTheme.typography.headlineMedium)
            OutlinedTextField(value = title, onValueChange = viewModel::setTitle,
                label = { Text("Título") }, modifier = Modifier.fillMaxWidth(), enabled = !uploading)
            Box {
                OutlinedButton(onClick = { expanded = true }, enabled = !uploading) {
                    Text(category.ifBlank { "Seleccionar categoría" })
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    viewModel.categories.forEach { option ->
                        DropdownMenuItem(text = { Text(option) }, onClick = {
                            viewModel.setCategory(option)
                            expanded = false
                        })
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(enabled = !uploading, onClick = {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) openCamera()
                    else cameraPermission.launch(Manifest.permission.CAMERA)
                }) { Text("Cámara") }
                OutlinedButton(enabled = !uploading, onClick = {
                    try { gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                    catch (e: Exception) { viewModel.showError("No se pudo abrir la galería") }
                }) { Text("Galería") }
            }
            val bitmap = photo
            if (bitmap != null) {
                Text("Vista previa", style = MaterialTheme.typography.titleMedium)
                Image(bitmap = bitmap.asImageBitmap(), contentDescription = "Vista previa de la fotografía",
                    modifier = Modifier.fillMaxWidth().height(260.dp), contentScale = ContentScale.Fit)
            } else if (uri != null) {
                Text("Vista previa", style = MaterialTheme.typography.titleMedium)
                AsyncImage(model = uri, contentDescription = "Vista previa de la galería",
                    modifier = Modifier.fillMaxWidth().height(260.dp), contentScale = ContentScale.Fit)
            } else Text("Selecciona una imagen")
            if (uploading) { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Publicando meme…") }
            Button(modifier = Modifier.fillMaxWidth(),
                enabled = !uploading && title.isNotBlank() && category.isNotBlank() && (uri != null || photo != null),
                onClick = viewModel::publish) { Text("Publicar meme") }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }
}
