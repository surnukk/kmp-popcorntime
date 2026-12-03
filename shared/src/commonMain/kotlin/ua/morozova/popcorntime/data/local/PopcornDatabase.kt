package ua.morozova.popcorntime.data.local

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import ua.morozova.popcorntime.data.local.dao.MovieDao
import ua.morozova.popcorntime.data.local.dao.MovieGenreDao
import ua.morozova.popcorntime.data.local.dao.MovieNoteDao
import ua.morozova.popcorntime.data.local.entity.MovieEntity
import ua.morozova.popcorntime.data.local.entity.MovieGenreEntity
import ua.morozova.popcorntime.data.local.entity.MovieNoteEntity
import androidx.room3.AutoMigration

@Database(
    entities = [MovieEntity::class, MovieNoteEntity::class, MovieGenreEntity::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)]
)
@ConstructedBy(PopcornDatabaseConstructor::class)
abstract class PopcornDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao
    abstract fun movieNoteDao(): MovieNoteDao
    abstract fun movieGenreDao(): MovieGenreDao
}

@Suppress("KotlinNoActualForExpect")
expect object PopcornDatabaseConstructor : RoomDatabaseConstructor<PopcornDatabase> {
    override fun initialize(): PopcornDatabase
}

fun getRoomDatabase(builder: RoomDatabase.Builder<PopcornDatabase>): PopcornDatabase =
    builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()