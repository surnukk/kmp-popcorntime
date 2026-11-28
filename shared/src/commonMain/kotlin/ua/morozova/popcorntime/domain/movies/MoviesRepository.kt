package ua.morozova.popcorntime.domain.movies

interface MoviesRepository {
    suspend fun getMovies(page: Int): Result<MoviesPage>
}
