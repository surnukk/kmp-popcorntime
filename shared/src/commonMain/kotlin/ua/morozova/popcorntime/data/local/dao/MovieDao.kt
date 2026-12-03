package ua.morozova.popcorntime.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow
import ua.morozova.popcorntime.data.local.entity.MovieEntity
import ua.morozova.popcorntime.data.local.entity.MovieGenreEntity
import ua.morozova.popcorntime.data.local.relation.MovieWithGenres
import ua.morozova.popcorntime.data.local.relation.MovieWithNote
import ua.morozova.popcorntime.data.local.entity.MovieNoteEntity

@Dao
interface MovieDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(movie: MovieEntity)

    @Insert
    suspend fun insertGenres(genres: List<MovieGenreEntity>)

    @Delete
    suspend fun delete(movie: MovieEntity)

    @Query("DELETE FROM movies WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM movies WHERE id = :id)")
    suspend fun exists(id: Int): Boolean

    @Query("SELECT * FROM movies ORDER BY saved_at DESC")
    fun observeAll(): Flow<List<MovieEntity>>

    @Query("SELECT id FROM movies")
    fun observeIds(): Flow<List<Int>>

    @Transaction
    suspend fun saveWithGenres(movie: MovieEntity, genres: List<MovieGenreEntity>) {
        insert(movie)
        insertGenres(genres)
    }

    @Transaction
    @Query("SELECT * FROM movies ORDER BY saved_at DESC")
    fun observeMovieWithNote(): Flow<List<MovieWithNote>>

    @Transaction
    @Query("SELECT * FROM movies ORDER BY saved_at DESC")
    fun observeMovieWithGenresList(): Flow<List<MovieWithGenres>>

    // ---- рецензії (таблиця movie_notes, зв'язок 1:1) ----

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: MovieNoteEntity)

    @Query("DELETE FROM movie_notes WHERE movie_id = :movieId")
    suspend fun deleteNote(movieId: Int)

    // якщо фільму ще немає в бібліотеці — додаємо його разом із жанрами, потім пишемо рецензію
    @Transaction
    suspend fun saveReview(
        movie: MovieEntity,
        genres: List<MovieGenreEntity>,
        note: MovieNoteEntity
    ) {
        if (!exists(movie.id)) {
            insert(movie)
            insertGenres(genres)
        }
        upsertNote(note)
    }
}