package ua.morozova.popcorntime.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow
import ua.morozova.popcorntime.data.local.entity.MovieNoteEntity

@Dao
interface MovieNoteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: MovieNoteEntity)

    @Update
    suspend fun update(note: MovieNoteEntity)

    @Query("DELETE FROM movie_notes WHERE movie_id = :movieId")
    suspend fun deleteById(movieId: Int)

    @Query("SELECT * FROM movie_notes")
    fun observeAll(): Flow<List<MovieNoteEntity>>
}