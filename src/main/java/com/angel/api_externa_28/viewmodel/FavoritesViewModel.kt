package com.angel.api_externa_28.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.angel.api_externa_28.data.repository.MovieRepository
import com.angel.api_externa_28.models.Movie
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val repository: MovieRepository
) : ViewModel() {

    // Convertimos el Flow a StateFlow de forma segura
    val favoriteMovies: StateFlow<List<Movie>> = repository.getFavoriteMovies()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000), // se mantiene vivo 5s después de que nadie lo observe
            initialValue = emptyList()
        )

    fun removeFromFavorites(movieId: Int) {
        viewModelScope.launch {
            repository.removeFromFavorites(movieId)
        }
    }

    fun toggleFavorite(movie: Movie) {
        viewModelScope.launch {
            if (movie.isFavorite) {
                repository.removeFromFavorites(movie.id)
            } else {
                repository.addToFavorites(movie)
            }
        }
    }
}