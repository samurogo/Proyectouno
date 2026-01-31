package com.angel.api_externa_28.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.angel.api_externa_28.data.repository.MovieRepository
import com.angel.api_externa_28.data.repository.MovieRepositoryMock
import com.angel.api_externa_28.models.Genre
import com.angel.api_externa_28.models.Movie
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    // Cambia a MovieRepositoryMock o MovieRepositoryImpl según estés usando la API real o mock
    private val repository: MovieRepository = MovieRepositoryMock.getInstance()

    private val _popularMovies = MutableStateFlow<List<Movie>>(emptyList())
    val popularMovies: StateFlow<List<Movie>> = _popularMovies.asStateFlow()

    private val _topRatedMovies = MutableStateFlow<List<Movie>>(emptyList())
    val topRatedMovies: StateFlow<List<Movie>> = _topRatedMovies.asStateFlow()

    private val _upcomingMovies = MutableStateFlow<List<Movie>>(emptyList())
    val upcomingMovies: StateFlow<List<Movie>> = _upcomingMovies.asStateFlow()

    private val _genres = MutableStateFlow<List<Genre>>(emptyList())
    val genres: StateFlow<List<Genre>> = _genres.asStateFlow()

    private val _selectedGenre = MutableStateFlow<Genre?>(null)
    val selectedGenre: StateFlow<Genre?> = _selectedGenre.asStateFlow()

    private val _filteredMovies = MutableStateFlow<List<Movie>>(emptyList())
    val filteredMovies: StateFlow<List<Movie>> = _filteredMovies.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val popularJob = launch { loadPopularMovies() }
                val topRatedJob = launch { loadTopRatedMovies() }
                val upcomingJob = launch { loadUpcomingMovies() }
                val genresJob = launch { loadGenres() }

                popularJob.join()
                topRatedJob.join()
                upcomingJob.join()
                genresJob.join()
            } catch (e: Exception) {
                _error.value = "Error al cargar datos: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun loadPopularMovies() {
        _popularMovies.value = repository.getPopularMovies()
    }

    private suspend fun loadTopRatedMovies() {
        _topRatedMovies.value = repository.getTopRatedMovies()
    }

    private suspend fun loadUpcomingMovies() {
        _upcomingMovies.value = repository.getUpcomingMovies()
    }

    private suspend fun loadGenres() {
        _genres.value = repository.getGenres()
    }

    fun selectGenre(genre: Genre?) {
        _selectedGenre.value = genre
        if (genre == null) {
            _filteredMovies.value = emptyList()
        } else {
            filterMoviesByGenre(genre)
        }
    }

    private fun filterMoviesByGenre(genre: Genre) {
        val allMovies = _popularMovies.value + _topRatedMovies.value + _upcomingMovies.value
        _filteredMovies.value = allMovies.distinctBy { it.id }
            .filter { it.genreIds.contains(genre.id) }
    }

    fun refreshData() {
        loadInitialData()
    }

    fun clearError() {
        _error.value = null
    }

    fun toggleFavorite(movie: Movie) {
        viewModelScope.launch {
            val isCurrentlyFavorite = movie.isFavorite
            val newFavoriteStatus = !isCurrentlyFavorite

            if (newFavoriteStatus) {
                repository.addToFavorites(movie)
            } else {
                repository.removeFromFavorites(movie.id)
            }

            // Actualizamos TODAS las listas visibles para reflejar el cambio inmediatamente
            val updateFavorite = { m: Movie ->
                if (m.id == movie.id) m.copy(isFavorite = newFavoriteStatus) else m
            }

            _popularMovies.value = _popularMovies.value.map(updateFavorite)
            _topRatedMovies.value = _topRatedMovies.value.map(updateFavorite)
            _upcomingMovies.value = _upcomingMovies.value.map(updateFavorite)
            _filteredMovies.value = _filteredMovies.value.map(updateFavorite)
        }
    }
}