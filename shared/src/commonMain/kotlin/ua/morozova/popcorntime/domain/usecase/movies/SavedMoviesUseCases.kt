package ua.morozova.popcorntime.domain.usecase.movies

import kotlinx.coroutines.flow.Flow
import ua.morozova.popcorntime.domain.movies.Movie
import ua.morozova.popcorntime.domain.movies.MovieReview
import ua.morozova.popcorntime.domain.movies.SavedMoviesRepository

class ObserveSavedMoviesUseCase(private val repository: SavedMoviesRepository) {
    operator fun invoke(): Flow<List<Movie>> = repository.observeSavedMovies()
}

class ObserveSavedMovieIdsUseCase(private val repository: SavedMoviesRepository) {
    operator fun invoke(): Flow<Set<Int>> = repository.observeSavedIds()
}

class ToggleSavedMovieUseCase(private val repository: SavedMoviesRepository) {
    suspend operator fun invoke(movie: Movie) = repository.toggleSaved(movie)
}

class ObserveReviewsUseCase(private val repository: SavedMoviesRepository) {
    operator fun invoke(): Flow<List<MovieReview>> = repository.observeReviews()
}

class SaveReviewUseCase(private val repository: SavedMoviesRepository) {
    suspend operator fun invoke(movie: Movie, score: Int?, text: String) =
        repository.saveReview(movie, score, text)
}

class RemoveReviewUseCase(private val repository: SavedMoviesRepository) {
    suspend operator fun invoke(movieId: Int) = repository.removeReview(movieId)
}