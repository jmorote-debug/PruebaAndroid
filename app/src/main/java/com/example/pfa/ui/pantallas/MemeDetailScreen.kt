package com.example.pfa.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pfa.di.AppModule
import com.example.pfa.ui.viewmodel.MemeDetailViewModel

@Composable
fun MemeDetailScreen(memeId: String, onBack: () -> Unit,
                     viewModel: MemeDetailViewModel = viewModel(key = memeId, factory = viewModelFactory {
                         initializer { MemeDetailViewModel(AppModule.provideMemeRepository(), memeId) }
                     })) {
    val memeState by viewModel.meme.collectAsState()
    val commentsState by viewModel.comments.collectAsState()
    val draft by viewModel.draft.collectAsState()
    val sending by viewModel.sending.collectAsState()
    val likePending by viewModel.likePending.collectAsState()
    val error by viewModel.error.collectAsState()
    val meme = memeState.data
    val comments = commentsState.data
    Scaffold { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().padding(16.dp)) {
            TextButton(onClick = onBack) { Text("← Volver") }
            (error ?: memeState.error ?: commentsState.error)?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (memeState.loading) CircularProgressIndicator()
            else if (meme == null) Text(if (memeState.error == null) "No se ha encontrado el meme" else "No se pudo cargar el meme")
            else {
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        meme?.let { current ->
                            MemeCard(current, viewModel.currentUserId, likePending, onLike = viewModel::toggleLike)
                        }
                    }
                    item { Text("Comentarios (${comments.size})", style = MaterialTheme.typography.titleLarge) }
                    if (commentsState.loading) item { CircularProgressIndicator() }
                    else if (comments.isEmpty() && commentsState.error == null) item { Text("Todavía no hay comentarios") }
                    items(comments, key = { it.id }) { comment ->
                        Column {
                            Text("@${comment.username}", style = MaterialTheme.typography.labelLarge)
                            Text(comment.text)
                            HorizontalDivider()
                        }
                    }
                }
                OutlinedTextField(value = draft, onValueChange = viewModel::setDraft,
                    label = { Text("Escribe un comentario") }, modifier = Modifier.fillMaxWidth(),
                    enabled = !sending, maxLines = 3)
                Button(onClick = viewModel::addComment,
                    enabled = draft.isNotBlank() && !sending && viewModel.currentUserId != null) {
                    Text(if (sending) "Enviando…" else "Comentar")
                }
            }
        }
    }
}
