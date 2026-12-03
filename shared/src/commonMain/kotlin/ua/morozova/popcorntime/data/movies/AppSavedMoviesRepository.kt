package ua.morozova.popcorntime.data.movies

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ua.morozova.popcorntime.data.local.dao.MovieDao
import ua.morozova.popcorntime.data.local.entity.MovieEntity
import ua.morozova.popcorntime.data.local.entity.MovieGenreEntity
import ua.morozova.popcorntime.data.local.entity.MovieNoteEntity
import ua.morozova.popcorntime.data.local.relation.MovieWithGenres
import ua.morozova.popcorntime.domain.movies.Movie
import ua.morozova.popcorntime.domain.movies.MovieReview
import ua.morozova.popcorntime.domain.movies.SavedMoviesRepository
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class AppSavedMoviesRepository(private val dao: MovieDao) : SavedMoviesRepository {

    override fun observeSavedMovies(): Flow<List<Movie>> =
        dao.observeMovieWithGenresList().map { list -> list.map { it.toDomain() } }

    override fun observeSavedIds(): Flow<Set<Int>> =
        dao.observeIds().map { it.toSet() }

    override suspend fun toggleSaved(movie: Movie) {
        if (dao.exists(movie.id)) {
            // жанри та рецензія видаляються самі (ON DELETE CASCADE)
            dao.deleteById(movie.id)
        } else {
            dao.saveWithGenres(
                movie = movie.toEntity(),
                genres = movie.toGenreEntities()
            )
        }
    }

    // 1:1 — беремо тільки ті фільми, у яких є нотатка
    override fun observeReviews(): Flow<List<MovieReview>> =
        dao.observeMovieWithNote().map { list ->
            list.mapNotNull { item ->
                item.note?.let { note ->
                    MovieReview(
                        movie = item.movie.toDomain(),
                        score = note.score,
                        text = note.fullText()
                    )
                }
            }
        }

    override suspend fun saveReview(movie: Movie, score: Int?, text: String) {
        dao.saveReview(
            movie = movie.toEntity(),
            genres = movie.toGenreEntities(),
            note = MovieNoteEntity.fromText(movieId = movie.id, text = text, score = score)
        )
    }

    override suspend fun removeReview(movieId: Int) {
        dao.deleteNote(movieId)
    }
}

private fun Movie.toGenreEntities() =
    genreIds.map { MovieGenreEntity(movieId = id, genreId = it) }

@OptIn(ExperimentalTime::class)
private fun Movie.toEntity() = MovieEntity(
    id = id,
    title = title,
    overview = overview,
    posterUrl = posterUrl,
    rating = rating,
    year = year,
    savedAt = Clock.System.now().toEpochMilliseconds()
)

private fun MovieEntity.toDomain() = Movie(
    id = id,
    title = title,
    overview = overview,
    posterUrl = posterUrl,
    rating = rating,
    year = year
)

private fun MovieWithGenres.toDomain() = Movie(
    id = movie.id,
    title = movie.title,
    overview = movie.overview,
    posterUrl = movie.posterUrl,
    rating = movie.rating,
    year = movie.year,
    genreIds = genres.map { it.genreId }
)