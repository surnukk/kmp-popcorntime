package ua.morozova.popcorntime.domain.movies

data class MovieReview(
    val movie: Movie,
    val score: Int?,
    val text: String
)