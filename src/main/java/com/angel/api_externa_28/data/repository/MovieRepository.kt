package com.angel.api_externa_28.data.repository

import com.angel.api_externa_28.models.Movie
import com.angel.api_externa_28.models.Genre
import com.angel.api_externa_28.models.Cast
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    // Operaciones de API
    suspend fun getPopularMovies(page: Int = 1): List<Movie>
    suspend fun getTopRatedMovies(page: Int = 1): List<Movie>
    suspend fun getUpcomingMovies(page: Int = 1): List<Movie>
    suspend fun getMovieDetails(movieId: Int): Movie
    suspend fun getMovieCredits(movieId: Int): List<Cast>
    suspend fun searchMovies(query: String, page: Int = 1): List<Movie>
    suspend fun getGenres(): List<Genre>
    suspend fun getSimilarMovies(movieId: Int, page: Int = 1): List<Movie>

    // Operaciones locales (Favoritos)
    suspend fun addToFavorites(movie: Movie)
    suspend fun removeFromFavorites(movieId: Int)
    fun getFavoriteMovies(): Flow<List<Movie>>
    suspend fun isFavorite(movieId: Int): Boolean
}