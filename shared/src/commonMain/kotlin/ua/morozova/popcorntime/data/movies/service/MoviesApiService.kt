package ua.morozova.popcorntime.data.movies.service

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import ua.morozova.popcorntime.data.movies.model.MovieDetailsResponse
import ua.morozova.popcorntime.data.movies.model.MoviesPageResponse
import ua.morozova.popcorntime.data.network.ApiConfig
import ua.morozova.popcorntime.data.network.bodyOrThrow
import ua.morozova.popcorntime.data.movies.model.ReviewsDto
import ua.morozova.popcorntime.data.network.tmdbLanguage
import ua.morozova.popcorntime.data.movies.model.SeriesPageResponse

class MoviesApiService(private val client: HttpClient) {

    suspend fun getItems(
        page: Int,
        query: String = "",
        genreId: Int? = null
    ): MoviesPageResponse {
        val path = when {
            query.isNotBlank() -> "search/movie"
            genreId != null -> "discover/movie"
            else -> "movie/popular"
        }
        return client.get("${ApiConfig.TMDB_BASE_URL}/$path") {
            parameter("api_key", ApiConfig.TMDB_API_KEY)
            parameter("page", page)
            parameter("language", tmdbLanguage())
            if (query.isNotBlank()) {
                parameter("query", query)
            } else if (genreId != null) {
                parameter("with_genres", genreId)
                parameter("sort_by", "popularity.desc")
            }
        }.bodyOrThrow()
    }

    suspend fun getDetails(id: Int): MovieDetailsResponse =
        client.get("${ApiConfig.TMDB_BASE_URL}/movie/$id") {
            parameter("api_key", ApiConfig.TMDB_API_KEY)
            parameter("language", tmdbLanguage())
            parameter(
                "append_to_response",
                "credits,videos,similar,watch/providers,release_dates"
            )
            // трейлери рідко є українською, тому беремо ще англійські
            parameter("include_video_language", "uk,en,null")
        }.bodyOrThrow()

    // відгуки окремо: вони фільтруються за мовою, а українських майже немає
    suspend fun getReviews(id: Int): ReviewsDto =
        client.get("${ApiConfig.TMDB_BASE_URL}/movie/$id/reviews") {
            parameter("api_key", ApiConfig.TMDB_API_KEY)
            parameter("language", "en-US")
        }.bodyOrThrow()

    suspend fun getPopularSeries(): SeriesPageResponse =
        client.get("${ApiConfig.TMDB_BASE_URL}/tv/popular") {
            parameter("api_key", ApiConfig.TMDB_API_KEY)
            parameter("language", tmdbLanguage())
            parameter("page", 1)
        }.bodyOrThrow()
}