package ua.morozova.popcorntime.domain.movies

import kotlinx.coroutines.flow.Flow

interface SavedMoviesRepository {
    fun observeSavedMovies(): Flow<List<Movie>>
    fun observeSavedIds(): Flow<Set<Int>>

    suspend fun toggleSaved(movie: Movie)

    fun observeReviews(): Flow<List<MovieReview>>
    suspend fun saveReview(movie: Movie, score: Int?, text: String)

    suspend fun removeReview(movieId: Int)
}