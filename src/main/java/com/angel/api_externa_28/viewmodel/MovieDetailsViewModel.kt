package com.angel.api_externa_28.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.angel.api_externa_28.data.repository.MovieRepositoryMock
import com.angel.api_externa_28.models.Cast
import com.angel.api_externa_28.models.Movie
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MovieDetailsViewModel : ViewModel() {

    private val repository = MovieRepositoryMock.getInstance()

    private val _movie = MutableStateFlow<Movie?>(null)
    val movie: StateFlow<Movie?> = _movie.asStateFlow()

    private val _cast = MutableStateFlow<List<Cast>>(emptyList())
    val cast: StateFlow<List<Cast>> = _cast.asStateFlow()

    private val _similarMovies = MutableStateFlow<List<Movie>>(emptyList())
    val similarMovies: StateFlow<List<Movie>> = _similarMovies.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    fun loadMovieDetails(movieId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                // Cargar detalles, créditos y películas similares en paralelo
                val movieJob = launch { loadMovie(movieId) }
                val castJob = launch { loadCast(movieId) }
                val similarJob = launch { loadSimilarMovies(movieId) }
                val favoriteJob = launch { checkIfFavorite(movieId) }

                movieJob.join()
                castJob.join()
                similarJob.join()
                favoriteJob.join()

            } catch (e: Exception) {
                _error.value = "Error al cargar detalles: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun loadMovie(movieId: Int) {
        _movie.value = repository.getMovieDetails(movieId)
    }

    private suspend fun loadCast(movieId: Int) {
        _cast.value = repository.getMovieCredits(movieId).take(10)
    }

    private suspend fun loadSimilarMovies(movieId: Int) {
        _similarMovies.value = repository.getSimilarMovies(movieId)
    }

    private suspend fun checkIfFavorite(movieId: Int) {
        _isFavorite.value = repository.isFavorite(movieId)
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val currentMovie = _movie.value ?: return@launch
            if (_isFavorite.value) {
                repository.removeFromFavorites(currentMovie.id)
                _isFavorite.value = false
                _movie.value = currentMovie.copy(isFavorite = false)
            } else {
                repository.addToFavorites(currentMovie)
                _isFavorite.value = true
                _movie.value = currentMovie.copy(isFavorite = true)
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}