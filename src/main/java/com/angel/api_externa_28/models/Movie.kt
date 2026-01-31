package com.angel.api_externa_28.models

data class Movie(
    val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val releaseDate: String?,
    val voteAverage: Double,
    val voteCount: Int,
    val popularity: Double,
    val genreIds: List<Int> = emptyList(),
    val genres: List<Genre> = emptyList(),
    val runtime: Int? = null,
    val isFavorite: Boolean = false
)

data class Genre(
    val id: Int,
    val name: String
)

data class Cast(
    val id: Int,
    val name: String,
    val character: String,
    val profilePath: String?
)

data class MovieDetails(
    val movie: Movie,
    val cast: List<Cast> = emptyList(),
    val similarMovies: List<Movie> = emptyList()
)