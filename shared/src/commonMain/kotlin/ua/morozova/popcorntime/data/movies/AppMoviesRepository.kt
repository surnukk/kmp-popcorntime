package ua.morozova.popcorntime.data.movies

import kotlinx.coroutines.CancellationException
import ua.morozova.popcorntime.data.movies.service.MoviesApiService
import ua.morozova.popcorntime.data.network.safeApiCall
import ua.morozova.popcorntime.domain.movies.MovieDetails
import ua.morozova.popcorntime.domain.movies.MoviesPage
import ua.morozova.popcorntime.domain.movies.MoviesRepository
import ua.morozova.popcorntime.domain.movies.Series

class AppMoviesRepository(private val api: MoviesApiService) : MoviesRepository {

    override suspend fun getMovies(page: Int, query: String, genreId: Int?): Result<MoviesPage> =
        safeApiCall { api.getItems(page, query, genreId).toDomain() }

    override suspend fun getMovieDetails(id: Int): Result<MovieDetails> = safeApiCall {
        val details = api.getDetails(id)
        val reviews = try {
            api.getReviews(id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        details.toDomain(reviews)
    }

    override suspend fun getPopularSeries(): Result<List<Series>> =
        safeApiCall { api.getPopularSeries().results.map { it.toDomain() } }
}