package ua.morozova.popcorntime.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey

@Entity(
    tableName = "movie_notes",
    foreignKeys = [
        ForeignKey(
            entity = MovieEntity::class,
            parentColumns = ["id"],
            childColumns = ["movie_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MovieNoteEntity(
    @PrimaryKey @ColumnInfo(name = "movie_id") val movieId: Int,
    val text: String,
    val score: Int?
)