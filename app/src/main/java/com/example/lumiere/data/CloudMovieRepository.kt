package com.example.lumiere.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore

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

    private fun MovieEntry.toMap() = mapOf(
        "title" to title,
        "posterPath" to posterPath,
        "watched" to watched,
        "wantToWatch" to wantToWatch,
        "favorite" to favorite,
        "rating" to rating.toDouble(),
        "updatedAt" to updatedAt
    )

    private companion object {
        const val TAG = "CloudMovieRepository"
    }
}