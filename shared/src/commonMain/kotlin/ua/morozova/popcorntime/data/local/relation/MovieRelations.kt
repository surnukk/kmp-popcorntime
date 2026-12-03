package ua.morozova.popcorntime.data.local.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import ua.morozova.popcorntime.data.local.entity.MovieEntity
import ua.morozova.popcorntime.data.local.entity.MovieGenreEntity
import ua.morozova.popcorntime.data.local.entity.MovieNoteEntity

data class MovieWithNote(
    @Embedded val movie: MovieEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["movie_id"])
    val note: MovieNoteEntity?
)

data class MovieWithGenres(
    @Embedded val movie: MovieEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["movie_id"])
    val genres: List<MovieGenreEntity>
)