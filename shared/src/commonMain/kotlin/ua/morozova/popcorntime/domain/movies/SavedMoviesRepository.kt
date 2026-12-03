package ua.morozova.popcorntime.domain.movies

import kotlinx.coroutines.flow.Flow

interface SavedMoviesRepository {
    fun observeSavedMovies(): Flow<List<Movie>>
    fun observeSavedIds(): Flow<Set<Int>>

    /** Якщо фільм уже збережений — видаляє (разом з рецензією), інакше зберігає. */
    suspend fun toggleSaved(movie: Movie)

    /** Переглянуті фільми: ті, що мають рецензію (1:1). */
    fun observeReviews(): Flow<List<MovieReview>>
    suspend fun saveReview(movie: Movie, score: Int?, text: String)

    /** Знімає позначку «переглянуто», фільм лишається у списку. */
    suspend fun removeReview(movieId: Int)
}