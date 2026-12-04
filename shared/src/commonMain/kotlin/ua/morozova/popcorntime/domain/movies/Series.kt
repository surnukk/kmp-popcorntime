package ua.morozova.popcorntime.domain.movies

data class Series(
    val id: Int,
    val title: String,
    val overview: String,
    val posterUrl: String?,
    val rating: Double,
    val year: String
)