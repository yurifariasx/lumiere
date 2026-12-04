package com.example.lumiere.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lumiere.data.Movie
import com.example.lumiere.data.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MediaKind { MOVIE, TV }

sealed interface SectionState {
    data object Loading : SectionState
    data object Error : SectionState
    data class Success(val movies: List<Movie>) : SectionState
}

data class HomeSection(
    val title: String,
    val genreId: Int?,
    val state: SectionState = SectionState.Loading
)

class HomeViewModel : ViewModel() {

    private val movieSections = MutableStateFlow(
        listOf(
            HomeSection("Populares", null),
            HomeSection("Ação", 28),
            HomeSection("Aventura", 12),
            HomeSection("Comédia", 35),
            HomeSection("Drama", 18),
            HomeSection("Terror", 27),
            HomeSection("Ficção científica", 878),
            HomeSection("Animação", 16),
            HomeSection("Romance", 10749)
        )
    )

    private val tvSections = MutableStateFlow(
        listOf(
            HomeSection("Populares", null),
            HomeSection("Ação e aventura", 10759),
            HomeSection("Comédia", 35),
            HomeSection("Drama", 18),
            HomeSection("Crime", 80),
            HomeSection("Mistério", 9648),
            HomeSection("Ficção científica e fantasia", 10765),
            HomeSection("Animação", 16),
            HomeSection("Família", 10751)
        )
    )

    private val _kind = MutableStateFlow(MediaKind.MOVIE)
    val kind: StateFlow<MediaKind> = _kind

    val sections: StateFlow<List<HomeSection>> =
        combine(_kind, movieSections, tvSections) { kind, movies, tv ->
            if (kind == MediaKind.MOVIE) movies else tv
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), movieSections.value)

    private var tvRequested = false

    init {
        movieSections.value.indices.forEach { load(MediaKind.MOVIE, it) }
    }

    fun selectKind(kind: MediaKind) {
        _kind.value = kind
        if (kind == MediaKind.TV && !tvRequested) {
            tvRequested = true
            tvSections.value.indices.forEach { load(MediaKind.TV, it) }
        }
    }

    fun retry(index: Int) = load(_kind.value, index)

    private fun sectionsFlow(kind: MediaKind) =
        if (kind == MediaKind.MOVIE) movieSections else tvSections

    private fun load(kind: MediaKind, index: Int) {
        val section = sectionsFlow(kind).value.getOrNull(index) ?: return
        val genreId = section.genreId
        viewModelScope.launch {
            setState(kind, index, SectionState.Loading)
            val result = try {
                val api = RetrofitClient.api
                val response = when (kind) {
                    MediaKind.MOVIE ->
                        if (genreId == null) api.getPopularMovies() else api.discoverMovies(genreId)
                    MediaKind.TV ->
                        if (genreId == null) api.getPopularTv() else api.discoverTv(genreId)
                }
                val type = if (kind == MediaKind.MOVIE) "movie" else "tv"
                SectionState.Success(
                    response.results
                        .filter { it.posterPath != null }
                        .map { it.copy(mediaType = type) }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SectionState.Error
            }
            setState(kind, index, result)
        }
    }

    private fun setState(kind: MediaKind, index: Int, state: SectionState) {
        sectionsFlow(kind).update { list ->
            list.mapIndexed { i, section ->
                if (i == index) section.copy(state = state) else section
            }
        }
    }
}