package com.example.pfa.ui.pantallas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.pfa.data.model.Meme
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pfa.di.AppModule
import com.example.pfa.ui.viewmodel.HomeViewModel

@Composable
fun HomeScreen(onMemeClick: (String) -> Unit, onCreateClick: () -> Unit, onLogout: () -> Unit,
               onSettings: () -> Unit,
               viewModel: HomeViewModel = viewModel(factory = viewModelFactory {
                   initializer { HomeViewModel(AppModule.provideMemeRepository()) }
               })) {
    val state by viewModel.memes.collectAsState()
    val error by viewModel.error.collectAsState()
    val pendingLikes by viewModel.pendingLikes.collectAsState()
    val memes = state.data
    val loading = state.loading
    Scaffold(
        floatingActionButton = { FloatingActionButton(onClick = onCreateClick) { Text("+", style = MaterialTheme.typography.headlineMedium) } }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Text("MemeZone", style = MaterialTheme.typography.headlineMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onSettings) { Text("Ajustes") }
                TextButton(onClick = onLogout) { Text("Cerrar sesión") }
            }
            (error ?: state.error)?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (loading) CircularProgressIndicator()
            else if (memes.isEmpty() && error == null && state.error == null) Text("Todavía no hay memes. ¡Publica el primero!")
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 90.dp)) {
                items(memes, key = { it.id }) { meme ->
                    MemeCard(meme, viewModel.currentUserId, meme.id in pendingLikes,
                        onOpen = { onMemeClick(meme.id) }, onLike = { viewModel.toggleLike(meme.id) })
                }
            }
        }
    }
}

@Composable
internal fun MemeCard(meme: Meme, currentUserId: String?, likePending: Boolean,
                      onOpen: (() -> Unit)? = null, onLike: () -> Unit) {
    val title = meme.title.ifBlank { meme.description }
    val liked = currentUserId != null && currentUserId in meme.likedBy
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("@${meme.username}", style = MaterialTheme.typography.labelLarge)
            Text(title, style = MaterialTheme.typography.titleLarge)
            if (meme.category.isNotBlank()) Text(meme.category, style = MaterialTheme.typography.labelMedium)
            AsyncImage(model = meme.imageUrl, contentDescription = title,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp, max = 360.dp)
                    .then(if (onOpen != null) Modifier.clickable { onOpen() } else Modifier))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onLike, enabled = !likePending && currentUserId != null) {
                    Text(if (liked) "♥ ${meme.likes} · Quitar like" else "♡ ${meme.likes} · Me gusta")
                }
                if (onOpen != null) TextButton(onClick = onOpen) { Text("Comentarios") }
            }
        }
    }
}

// Tema 3.1: previsualización independiente de Firebase.
@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun MemeCardPreview() {
    MaterialTheme {
        MemeCard(
            meme = Meme(username = "usuario", title = "Ejemplo de meme", category = "Humor", likes = 2),
            currentUserId = "preview", likePending = false, onOpen = {}, onLike = {}
        )
    }
}
