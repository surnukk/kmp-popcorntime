package ua.morozova.popcorntime.data.movies.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ua.morozova.popcorntime.data.network.ApiConfig
import ua.morozova.popcorntime.domain.movies.Series

@Serializable
data class SeriesPageResponse(
    val results: List<SeriesResponse> = emptyList()
)

@Serializable
data class SeriesResponse(
    val id: Int,
    val name: String,
    val overview: String = "",
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("vote_average") val voteAverage: Double = 0.0,
    @SerialName("first_air_date") val firstAirDate: String = ""
) {
    fun toDomain() = Series(
        id = id,
        title = name,
        overview = overview,
        posterUrl = posterPath?.let { ApiConfig.TMDB_IMAGE_URL + it },
        rating = voteAverage,
        year = firstAirDate.take(4)
    )
}