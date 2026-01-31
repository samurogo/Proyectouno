package com.angel.api_externa_28.utils

object Constants {
    const val BASE_URL = "https://api.themoviedb.org/3/"
    const val BASE_IMAGE_URL = "https://image.tmdb.org/t/p/"

    // ← Aquí pon tu clave real
    const val API_KEY = "0fc0e45c79159b89bfa6752d7f53c9c2"

    object ImageSize {
        const val WIDTH_92 = "w92"
        const val WIDTH_154 = "w154"
        const val WIDTH_185 = "w185"
        const val WIDTH_342 = "w342"
        const val WIDTH_500 = "w500"
        const val WIDTH_780 = "w780"
        const val ORIGINAL = "original"
    }

    object Routes {
        const val HOME = "home"
        const val DETAILS = "details/{movieId}"
        const val FAVORITES = "favorites"
        const val SEARCH = "search"
    }
}