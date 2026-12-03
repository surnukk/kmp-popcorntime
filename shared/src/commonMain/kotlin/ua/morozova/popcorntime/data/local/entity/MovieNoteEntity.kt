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
    val summary: String,
    val details: String?,
    val score: Int?
) {
    fun fullText(): String = if (details == null) summary else "$summary\n$details"

    companion object {
        fun fromText(movieId: Int, text: String, score: Int?): MovieNoteEntity {
            val i = text.indexOf('\n')
            return if (i < 0) MovieNoteEntity(movieId, text, null, score)
            else MovieNoteEntity(movieId, text.substring(0, i), text.substring(i + 1), score)
        }
    }
}