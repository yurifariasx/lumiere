package com.example.lumiere.data

import com.google.gson.annotations.SerializedName

data class Movie(
    val id: Int,
    @SerializedName(value = "title", alternate = ["name"]) val title: String,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("vote_average") val voteAverage: Double,
    @SerializedName(value = "release_date", alternate = ["first_air_date"]) val releaseDate: String?,
    @SerializedName("media_type") val mediaType: String? = null
)

data class MovieResponse(val results: List<Movie>)

data class MovieDetails(
    val id: Int,
    @SerializedName(value = "title", alternate = ["name"]) val title: String,
    val overview: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("vote_average") val voteAverage: Double,
    @SerializedName(value = "release_date", alternate = ["first_air_date"]) val releaseDate: String?,
    val runtime: Int?,
    @SerializedName("episode_run_time") val episodeRunTime: List<Int>?,
    @SerializedName("number_of_seasons") val numberOfSeasons: Int?,
    @SerializedName("number_of_episodes") val numberOfEpisodes: Int?,
    val genres: List<Genre> = emptyList(),
    val credits: Credits?
)

data class Genre(val name: String)
data class Credits(val cast: List<CastMember> = emptyList())
data class CastMember(val name: String, val character: String?)