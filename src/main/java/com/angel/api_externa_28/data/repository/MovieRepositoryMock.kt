package com.angel.api_externa_28.data.repository

import com.angel.api_externa_28.data.remote.ApiClient
import com.angel.api_externa_28.models.Cast
import com.angel.api_externa_28.models.Genre
import com.angel.api_externa_28.models.Movie
import com.angel.api_externa_28.utils.toCast
import com.angel.api_externa_28.utils.toGenre
import com.angel.api_externa_28.utils.toMovie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MovieRepositoryMock : MovieRepository {   // Cambia a MovieRepositoryImpl si prefieres

    private val api = ApiClient.movieApi

    private val _favorites = MutableStateFlow<List<Movie>>(emptyList())

    override suspend fun getPopularMovies(page: Int): List<Movie> {
        return api.getPopularMovies(page).results.map { it.toMovie() }
    }

    override suspend fun getTopRatedMovies(page: Int): List<Movie> {
        return api.getTopRatedMovies(page).results.map { it.toMovie() }
    }

    override suspend fun getUpcomingMovies(page: Int): List<Movie> {
        return api.getUpcomingMovies(page).results.map { it.toMovie() }
    }

    override suspend fun getMovieDetails(movieId: Int): Movie {
        return api.getMovieDetails(movieId).toMovie()
    }

    override suspend fun getMovieCredits(movieId: Int): List<Cast> {
        return api.getMovieCredits(movieId).cast
            .sortedBy { it.order }
            .take(12)
            .map { it.toCast() }
    }

    override suspend fun searchMovies(query: String, page: Int): List<Movie> {
        return api.searchMovies(query, page).results.map { it.toMovie() }
    }

    override suspend fun getGenres(): List<Genre> {
        return api.getGenres().genres.map { it.toGenre() }
    }

    override suspend fun getSimilarMovies(movieId: Int, page: Int): List<Movie> {
        return api.getSimilarMovies(movieId, page).results.map { it.toMovie() }
    }

    override suspend fun addToFavorites(movie: Movie) {
        val current = _favorites.value.toMutableList()
        if (!current.any { it.id == movie.id }) {
            current.add(movie.copy(isFavorite = true))
            _favorites.value = current
        }
    }

    override suspend fun removeFromFavorites(movieId: Int) {
        val current = _favorites.value.toMutableList()
        current.removeAll { it.id == movieId }
        _favorites.value = current
    }

    override fun getFavoriteMovies(): Flow<List<Movie>> = _favorites.asStateFlow()

    override suspend fun isFavorite(movieId: Int): Boolean {
        return _favorites.value.any { it.id == movieId }
    }

    companion object {
        @Volatile private var instance: MovieRepositoryMock? = null

        fun getInstance(): MovieRepositoryMock {
            return instance ?: synchronized(this) {
                instance ?: MovieRepositoryMock().also { instance = it }
            }
        }
    }
}