package ua.morozova.popcorntime.data.movies.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ua.morozova.popcorntime.data.network.ApiConfig
import ua.morozova.popcorntime.domain.movies.Movie
import ua.morozova.popcorntime.domain.movies.MoviesPage

@Serializable
data class MovieResponse(
    val id: Int,
    val title: String,
    val overview: String = "",
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("vote_average") val voteAverage: Double = 0.0,
    @SerialName("release_date") val releaseDate: String = "",
    @SerialName("genre_ids") val genreIds: List<Int> = emptyList()
) {
    fun toDomain() = Movie(
        id = id,
        title = title,
        overview = overview,
        posterUrl = posterPath?.let { ApiConfig.TMDB_IMAGE_URL + it },
        rating = voteAverage,
        year = releaseDate.take(4),
        genreIds = genreIds
    )
}

@Serializable
data class MoviesPageResponse(
    val page: Int,
    val results: List<MovieResponse>,
    @SerialName("total_pages") val totalPages: Int,
    @SerialName("total_results") val totalResults: Int
) {
    fun toDomain() = MoviesPage(
        items = results.map { it.toDomain() },
        total = totalResults,
        hasMore = page < totalPages
    )
}