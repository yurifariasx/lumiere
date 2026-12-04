package com.example.lumiere.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lumiere.data.Movie
import com.example.lumiere.data.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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

    private val _sections = MutableStateFlow(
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
    val sections: StateFlow<List<HomeSection>> = _sections

    init {
        _sections.value.indices.forEach { load(it) }
    }

    fun retry(index: Int) = load(index)

    private fun load(index: Int) {
        val genreId = _sections.value.getOrNull(index)?.genreId
            ?: if (index == 0) null else return
        viewModelScope.launch {
            setState(index, SectionState.Loading)
            val result = try {
                val movies = if (genreId == null) {
                    RetrofitClient.api.getPopularMovies().results
                } else {
                    RetrofitClient.api.discoverMovies(genreId).results
                }
                SectionState.Success(movies.filter { it.posterPath != null })
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("HomeViewModel", "Falha ao carregar a seção", e)
                SectionState.Error
            }
            setState(index, result)
        }
    }

    private fun setState(index: Int, state: SectionState) {
        _sections.update { list ->
            list.mapIndexed { i, section ->
                if (i == index) section.copy(state = state) else section
            }
        }
    }
}