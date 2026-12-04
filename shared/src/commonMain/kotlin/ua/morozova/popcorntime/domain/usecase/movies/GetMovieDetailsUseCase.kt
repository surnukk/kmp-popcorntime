package ua.morozova.popcorntime.domain.usecase.movies

import ua.morozova.popcorntime.domain.movies.MovieDetails
import ua.morozova.popcorntime.domain.movies.MoviesRepository

class GetMovieDetailsUseCase(private val repository: MoviesRepository) {
    suspend operator fun invoke(id: Int): Result<MovieDetails> =
        repository.getMovieDetails(id)
}