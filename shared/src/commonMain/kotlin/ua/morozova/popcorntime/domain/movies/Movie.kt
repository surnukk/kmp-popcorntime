package ua.morozova.popcorntime.domain.movies

data class Movie(
    val id: Int,
    val title: String,
    val overview: String,
    val posterUrl: String?,
    val rating: Double,
    val year: String
)

data class MoviesPage(
    val items: List<Movie>,
    val total: Int,
    val hasMore: Boolean
)