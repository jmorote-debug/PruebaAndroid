package com.example.pfa.ui.viewmodel

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pfa.data.model.Comment
import com.example.pfa.data.model.Meme
import com.example.pfa.data.repository.MemeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// Estado observable: la pantalla solo dibuja los datos y comunica acciones.
data class ReadState<T>(val data: T, val loading: Boolean = true, val error: String? = null)

private fun <T> Flow<T>.asUiState(initial: T): Flow<ReadState<T>> =
    map { ReadState(it, loading = false) }
        .onStart { emit(ReadState(initial)) }
        .catch { emit(ReadState(initial, loading = false, error = it.message ?: "Error de lectura")) }

class HomeViewModel(private val repository: MemeRepository) : ViewModel() {
    val memes = repository.memes.asUiState(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReadState(emptyList<Meme>()))
    val currentUserId get() = repository.currentUserId
    private val _pendingLikes = MutableStateFlow<Set<String>>(emptySet())
    val pendingLikes = _pendingLikes.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun toggleLike(id: String) {
        if (id in _pendingLikes.value) return
        _pendingLikes.value = _pendingLikes.value + id
        _error.value = null
        viewModelScope.launch {
            try { repository.toggleLike(id) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { _error.value = e.message ?: "No se pudo actualizar el like" }
            finally { _pendingLikes.value = _pendingLikes.value - id }
        }
    }
}

class MemeDetailViewModel(private val repository: MemeRepository, private val memeId: String) : ViewModel() {
    val meme = repository.observeMeme(memeId).asUiState(null)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReadState<Meme?>(null))
    val comments = repository.observeComments(memeId).asUiState(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReadState(emptyList<Comment>()))
    val currentUserId get() = repository.currentUserId
    private val _draft = MutableStateFlow("")
    val draft = _draft.asStateFlow()
    private val _sending = MutableStateFlow(false)
    val sending = _sending.asStateFlow()
    private val _likePending = MutableStateFlow(false)
    val likePending = _likePending.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun setDraft(text: String) { if (text.length <= 500 && !_sending.value) _draft.value = text }
    fun toggleLike() {
        if (_likePending.value) return
        _likePending.value = true
        _error.value = null
        viewModelScope.launch {
            try { repository.toggleLike(memeId) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { _error.value = e.message ?: "No se pudo actualizar el like" }
            finally { _likePending.value = false }
        }
    }
    fun addComment() {
        if (_sending.value || _draft.value.isBlank()) return
        _sending.value = true
        _error.value = null
        viewModelScope.launch {
            try { repository.addComment(memeId, _draft.value); _draft.value = "" }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { _error.value = e.message ?: "No se pudo publicar el comentario" }
            finally { _sending.value = false }
        }
    }
}

class CreateMemeViewModel(private val repository: MemeRepository) : ViewModel() {
    val categories = listOf("Humor", "Videojuegos", "Animales", "Deportes", "Series y películas", "Otros")
    private val _title = MutableStateFlow("")
    val title = _title.asStateFlow()
    private val _category = MutableStateFlow("")
    val category = _category.asStateFlow()
    private val _photo = MutableStateFlow<Bitmap?>(null)
    val photo = _photo.asStateFlow()
    private val _uri = MutableStateFlow<Uri?>(null)
    val uri = _uri.asStateFlow()
    private val _uploading = MutableStateFlow(false)
    val uploading = _uploading.asStateFlow()
    private val _published = MutableStateFlow(false)
    val published = _published.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun setTitle(text: String) { if (text.length <= 120) _title.value = text }
    fun setCategory(value: String) { if (value in categories) _category.value = value }
    fun setPhoto(bitmap: Bitmap) { _photo.value = bitmap; _uri.value = null; _error.value = null }
    fun setUri(uri: Uri) { _uri.value = uri; _photo.value = null; _error.value = null }
    fun showError(message: String) { _error.value = message }
    fun consumePublished() { _published.value = false }

    fun publish() {
        if (_uploading.value || _published.value) return
        _uploading.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                repository.publish(_uri.value, _photo.value, _title.value, _category.value)
                _published.value = true
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { _error.value = e.message ?: "No se pudo publicar el meme" }
            finally { _uploading.value = false }
        }
    }
}
