package com.example.lumiere.data

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class CloudMovieRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    private fun movies(): CollectionReference? {
        val uid = auth.currentUser?.uid ?: return null
        return firestore.collection("users").document(uid).collection("movies")
    }

    fun upsert(entry: MovieEntry) {
        movies()
            ?.document(entry.movieId.toString())
            ?.set(entry.toMap())
            ?.addOnFailureListener { Log.w(TAG, "Falha ao salvar na nuvem", it) }
    }

    fun delete(movieId: Int) {
        movies()
            ?.document(movieId.toString())
            ?.delete()
            ?.addOnFailureListener { Log.w(TAG, "Falha ao remover da nuvem", it) }
    }

    fun upsertAll(entries: List<MovieEntry>) {
        val col = movies() ?: return
        entries.chunked(400).forEach { chunk ->
            val batch = firestore.batch()
            chunk.forEach { batch.set(col.document(it.movieId.toString()), it.toMap()) }
            batch.commit().addOnFailureListener { Log.w(TAG, "Falha no envio em lote", it) }
        }
    }

    /** Devolve a lista da nuvem, ou null se não houver usuário logado. */
    suspend fun fetchAll(): List<MovieEntry>? {
        val col = movies() ?: return null
        val snapshot = col.get().await()
        return snapshot.documents.mapNotNull { doc ->
            val id = doc.id.toIntOrNull() ?: return@mapNotNull null
            val title = doc.getString("title") ?: return@mapNotNull null
            MovieEntry(
                movieId = id,
                title = title,
                posterPath = doc.getString("posterPath"),
                watched = doc.getBoolean("watched") ?: false,
                wantToWatch = doc.getBoolean("wantToWatch") ?: false,
                favorite = doc.getBoolean("favorite") ?: false,
                rating = (doc.getDouble("rating") ?: 0.0).toFloat(),
                updatedAt = doc.getLong("updatedAt") ?: 0L
            )
        }
    }

    private fun MovieEntry.toMap() = mapOf(
        "title" to title,
        "posterPath" to posterPath,
        "watched" to watched,
        "wantToWatch" to wantToWatch,
        "favorite" to favorite,
        "rating" to rating.toDouble(),
        "updatedAt" to updatedAt
    )

    private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { cont.resume(it) }
        addOnFailureListener { cont.resumeWithException(it) }
    }

    private companion object {
        const val TAG = "CloudMovieRepository"
    }
}