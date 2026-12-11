package com.example.pfa.data.repository

import android.graphics.Bitmap
import android.net.Uri
import com.example.pfa.data.model.Comment
import com.example.pfa.data.model.Meme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class MemeRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    private val collection = firestore.collection("memes")
    val currentUserId: String? get() = auth.currentUser?.uid

    // Tema 3.2: listener de Firestore convertido en un Flow.
    val memes: Flow<List<Meme>> = callbackFlow {
        val listener = collection.orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                try {
                    val lista = snapshot?.documents?.mapNotNull { doc ->
                        doc.toObject(Meme::class.java)?.copy(id = doc.id)
                    } ?: emptyList()
                    trySend(lista)
                } catch (e: Exception) { close(e) }
            }
        awaitClose { listener.remove() }
    }

    fun observeMeme(id: String): Flow<Meme?> = callbackFlow {
        val listener = collection.document(id).addSnapshotListener { doc, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            try {
                trySend(doc?.let { it.toObject(Meme::class.java)?.copy(id = it.id) })
            } catch (e: Exception) { close(e) }
        }
        awaitClose { listener.remove() }
    }

    fun observeComments(id: String): Flow<List<Comment>> = callbackFlow {
        val listener = collection.document(id).collection("comments")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                try {
                    val lista = snapshot?.documents?.mapNotNull { doc ->
                        doc.toObject(Comment::class.java)?.copy(id = doc.id)
                    } ?: emptyList()
                    trySend(lista)
                } catch (e: Exception) { close(e) }
            }
        awaitClose { listener.remove() }
    }

    // La transacción mantiene el contador coherente si hay varios usuarios.
    suspend fun toggleLike(id: String) {
        val uid = requireUser()
        val ref = collection.document(id)
        firestore.runTransaction { transaction ->
            val meme = transaction.get(ref).toObject(Meme::class.java)
                ?: error("El meme no existe")
            val likedBy = meme.likedBy.toMutableSet()
            if (!likedBy.add(uid)) likedBy.remove(uid)
            transaction.update(ref, mapOf("likedBy" to likedBy.toList(), "likes" to likedBy.size))
        }.await()
    }

    private fun requireUser(): String = currentUserId ?: error("Inicia sesión primero")

    private suspend fun username(uid: String): String = firestore.collection("users")
        .document(uid).get().await().getString("username")
        ?.takeIf { it.isNotBlank() } ?: "Usuario"

    suspend fun addComment(id: String, text: String) {
        val uid = requireUser()
        val content = text.trim()
        require(content.isNotEmpty() && content.length <= 500) { "Escribe entre 1 y 500 caracteres" }
        val ref = collection.document(id).collection("comments").document()
        ref.set(Comment(ref.id, uid, username(uid), content, System.currentTimeMillis())).await()
    }

    suspend fun publish(uri: Uri?, bitmap: Bitmap?, title: String, category: String) {
        val uid = requireUser()
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty() && cleanTitle.length <= 120 && category.isNotBlank()) {
            "Completa el título y la categoría"
        }
        require(uri != null || bitmap != null) { "Selecciona una imagen" }
        val name = username(uid)
        val doc = collection.document()
        val ref = FirebaseStorage.getInstance().reference.child("memes/$uid/${doc.id}")
        if (bitmap != null) {
            val bytes = withContext(Dispatchers.IO) {
                ByteArrayOutputStream().use { output ->
                    check(bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)) { "No se pudo preparar la foto" }
                    output.toByteArray()
                }
            }
            val metadata = StorageMetadata.Builder().setContentType("image/jpeg").build()
            ref.putBytes(bytes, metadata).await()
        } else if (uri != null) {
            ref.putFile(uri).await()
        }
        try {
            val url = ref.downloadUrl.await()
            val meme = Meme(id = doc.id, userId = uid, username = name,
                imageUrl = url.toString(), description = cleanTitle, title = cleanTitle,
                category = category, createdAt = System.currentTimeMillis())
            doc.set(meme).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ref.delete() // Limpieza de mejor esfuerzo si falla Firestore.
            throw e
        }
    }
}
