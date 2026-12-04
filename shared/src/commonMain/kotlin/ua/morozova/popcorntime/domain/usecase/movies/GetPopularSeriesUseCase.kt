package ua.morozova.popcorntime.domain.usecase.movies

import ua.morozova.popcorntime.domain.movies.MoviesRepository
import ua.morozova.popcorntime.domain.movies.Series

class GetPopularSeriesUseCase(private val repository: MoviesRepository) {
    suspend operator fun invoke(): Result<List<Series>> = repository.getPopularSeries()
}