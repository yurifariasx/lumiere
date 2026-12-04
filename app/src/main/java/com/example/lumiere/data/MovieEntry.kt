package com.example.lumiere.data

import androidx.room.Entity

@Entity(tableName = "movie_entries", primaryKeys = ["movieId", "mediaType"])
data class MovieEntry(
    val movieId: Int,
    val mediaType: String = "movie",
    val title: String,
    val posterPath: String?,
    val watched: Boolean = false,
    val wantToWatch: Boolean = false,
    val favorite: Boolean = false,
    val rating: Float = 0f,
    val updatedAt: Long = System.currentTimeMillis()
)