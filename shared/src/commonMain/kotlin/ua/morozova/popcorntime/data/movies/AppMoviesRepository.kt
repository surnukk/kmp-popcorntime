package ua.morozova.popcorntime.data.movies

import ua.morozova.popcorntime.data.movies.service.MoviesApiService
import ua.morozova.popcorntime.data.network.safeApiCall
import ua.morozova.popcorntime.domain.movies.MoviesPage
import ua.morozova.popcorntime.domain.movies.MoviesRepository

class AppMoviesRepository(private val api: MoviesApiService) : MoviesRepository {
    override suspend fun getMovies(page: Int): Result<MoviesPage> =
        safeApiCall { api.getItems(page).toDomain() }
}