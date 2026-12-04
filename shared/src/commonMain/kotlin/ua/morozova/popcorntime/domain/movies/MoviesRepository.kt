package ua.morozova.popcorntime.domain.movies

interface MoviesRepository {
    suspend fun getMovies(page: Int, query: String = "", genreId: Int? = null): Result<MoviesPage>
    suspend fun getMovieDetails(id: Int): Result<MovieDetails>
    suspend fun getPopularSeries(): Result<List<Series>>
}