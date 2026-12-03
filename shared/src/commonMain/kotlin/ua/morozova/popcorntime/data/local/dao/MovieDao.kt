package ua.morozova.popcorntime.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow
import ua.morozova.popcorntime.data.local.entity.MovieEntity

@Dao
interface MovieDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(movie: MovieEntity)

    @Delete
    suspend fun delete(movie: MovieEntity)

    @Query("DELETE FROM movies WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("SELECT * FROM movies ORDER BY saved_at DESC")
    fun observeAll(): Flow<List<MovieEntity>>

    @Query("SELECT id FROM movies")
    fun observeIds(): Flow<List<Int>>
}