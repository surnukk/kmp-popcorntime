package ua.morozova.popcorntime.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow
import ua.morozova.popcorntime.data.local.entity.MovieGenreEntity

@Dao
interface MovieGenreDao {

    @Insert
    suspend fun insert(genre: MovieGenreEntity)

    @Insert
    suspend fun insertAll(genres: List<MovieGenreEntity>)

    @Update
    suspend fun update(genre: MovieGenreEntity)

    @Query("DELETE FROM movie_genres WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM movie_genres")
    fun observeAll(): Flow<List<MovieGenreEntity>>
}