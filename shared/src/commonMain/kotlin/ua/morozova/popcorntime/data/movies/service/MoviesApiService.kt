package ua.morozova.popcorntime.data.movies.service

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import ua.morozova.popcorntime.data.movies.model.MoviesPageResponse
import ua.morozova.popcorntime.data.network.ApiConfig
import ua.morozova.popcorntime.data.network.bodyOrThrow

class MoviesApiService(private val client: HttpClient) {
    suspend fun getItems(page: Int): MoviesPageResponse =
        client.get("${ApiConfig.TMDB_BASE_URL}/movie/popular") {
            parameter("api_key", ApiConfig.TMDB_API_KEY)
            parameter("page", page)
            parameter("language", "uk-UA")
        }.bodyOrThrow()
}