package ua.morozova.popcorntime.domain.usecase.movies

import ua.morozova.popcorntime.domain.movies.MoviesPage
import ua.morozova.popcorntime.domain.movies.MoviesRepository

class GetMoviesPageUseCase(private val repository: MoviesRepository) {
    suspend operator fun invoke(page: Int): Result<MoviesPage> =
        repository.getMovies(page)
}