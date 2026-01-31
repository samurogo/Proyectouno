package com.angel.api_externa_28.utils

import com.angel.api_externa_28.data.remote.dto.*
import com.angel.api_externa_28.models.Cast
import com.angel.api_externa_28.models.Genre
import com.angel.api_externa_28.models.Movie

fun MovieDto.toMovie(): Movie {
    return Movie(
        id = id,
        title = title,
        overview = overview,
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseDate = releaseDate,
        voteAverage = voteAverage,
        voteCount = voteCount,
        popularity = popularity,
        genreIds = genreIds
    )
}

fun MovieDetailDto.toMovie(): Movie {
    return Movie(
        id = id,
        title = title,
        overview = overview,
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseDate = releaseDate,
        voteAverage = voteAverage,
        voteCount = voteCount,
        popularity = popularity,
        runtime = runtime,
        genres = genres?.map { it.toGenre() } ?: emptyList()
    )
}

fun GenreDto.toGenre(): Genre {
    return Genre(
        id = id,
        name = name
    )
}

fun CastDto.toCast(): Cast {
    return Cast(
        id = id,
        name = name,
        character = character,
        profilePath = profilePath
    )
}

fun String?.toFullImageUrl(size: String = Constants.ImageSize.WIDTH_500): String {
    return if (this != null && this.isNotBlank()) {
        "${Constants.BASE_IMAGE_URL}$size$this"
    } else {
        ""
    }
}

// CAMBIA: Convierte estas funciones de extensión en funciones normales
fun formatRating(rating: Double): String {
    return String.format("%.1f", rating)
}

fun toRuntimeString(minutes: Int?): String {
    if (minutes == null) return "N/A"
    val hours = minutes / 60
    val mins = minutes % 60
    return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
}