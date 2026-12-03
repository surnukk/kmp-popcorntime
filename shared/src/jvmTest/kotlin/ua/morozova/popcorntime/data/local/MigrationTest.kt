package ua.morozova.popcorntime.data.local

import androidx.room3.Room
import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Rule

class MigrationTest {

    private val databasePath = Files.createTempDirectory("migration-test").resolve("test.db")

    @get:Rule
    val helper = MigrationTestHelper(
        schemaDirectoryPath = Path.of("schemas"),
        databasePath = databasePath,
        driver = BundledSQLiteDriver(),
        databaseClass = PopcornDatabase::class,
        databaseFactory = { PopcornDatabaseConstructor.initialize() },
    )

    @Test
    fun migrate1To2_oldRowsGetDefaultValue() = runTest {
        helper.createDatabase(1).apply {
            execSQL("INSERT INTO movies (id, title, overview, poster_url, rating, year, saved_at) VALUES (1, 'Dune', 'Sand', NULL, 8.1, '2021', 100)")
            execSQL("INSERT INTO movies (id, title, overview, poster_url, rating, year, saved_at) VALUES (2, 'Heat', 'Cops', 'url', 8.3, '1995', 200)")
            close()
        }

        val connection = helper.runMigrationsAndValidate(2)

        connection.querySingleRow("SELECT COUNT(*) FROM movies WHERE is_favorite = 0") { assertEquals(2, getLong(0)) }
        connection.querySingleRow("SELECT title, year, saved_at FROM movies WHERE id = 1") {
            assertEquals("Dune", getText(0)); assertEquals("2021", getText(1)); assertEquals(100, getLong(2))
        }
        connection.close()
    }

    @Test
    fun migrate2To3_dataKeptInRenamedColumn() = runTest {
        helper.createDatabase(2).apply {
            execSQL("INSERT INTO movies (id, title, overview, poster_url, rating, year, saved_at, is_favorite) VALUES (1, 'Dune', 'Sand', NULL, 8.1, '2021', 100, 1)")
            close()
        }

        val connection = helper.runMigrationsAndValidate(3)

        connection.querySingleRow("SELECT release_year, is_favorite, title FROM movies WHERE id = 1") {
            assertEquals("2021", getText(0)); assertEquals(1, getLong(1)); assertEquals("Dune", getText(2))
        }
        connection.close()
    }

    @Test
    fun migrate3To4_splitsTextKeepsIdsAndRelations() = runTest {
        helper.createDatabase(3).apply {
            execSQL("INSERT INTO movies (id, title, overview, poster_url, rating, release_year, saved_at, is_favorite) VALUES (10, 'Dune', 'Sand', NULL, 8.1, '2021', 100, 0)")
            execSQL("INSERT INTO movies (id, title, overview, poster_url, rating, release_year, saved_at, is_favorite) VALUES (20, 'Heat', 'Cops', NULL, 8.3, '1995', 200, 0)")
            execSQL("INSERT INTO movies (id, title, overview, poster_url, rating, release_year, saved_at, is_favorite) VALUES (30, 'Alien', 'Space', NULL, 8.5, '1979', 300, 0)")
            execSQL("INSERT INTO movie_genres (id, movie_id, genre_id) VALUES (1, 10, 878)")
            execSQL("INSERT INTO movie_notes (movie_id, text, score) VALUES (10, 'Great' || char(10) || 'Long review' || char(10) || 'second line', 9)")
            execSQL("INSERT INTO movie_notes (movie_id, text, score) VALUES (20, 'One line only', NULL)")
            execSQL("INSERT INTO movie_notes (movie_id, text, score) VALUES (30, 'Trailing' || char(10), 7)")
            close()
        }

        val connection = helper.runMigrationsAndValidate(4, listOf(MIGRATION_3_4))

        connection.querySingleRow("SELECT summary, details, score FROM movie_notes WHERE movie_id = 10") {
            assertEquals("Great", getText(0))
            assertEquals("Long review\nsecond line", getText(1))
            assertEquals(9, getLong(2))
        }
        connection.querySingleRow("SELECT summary, details, score FROM movie_notes WHERE movie_id = 20") {
            assertEquals("One line only", getText(0))
            assertTrue(isNull(1)); assertTrue(isNull(2))
        }
        connection.querySingleRow("SELECT summary, details FROM movie_notes WHERE movie_id = 30") {
            assertEquals("Trailing", getText(0)); assertEquals("", getText(1))
        }
        connection.querySingleRow("SELECT COUNT(*), MIN(movie_id), MAX(movie_id) FROM movie_notes") {
            assertEquals(3, getLong(0)); assertEquals(10, getLong(1)); assertEquals(30, getLong(2))
        }
        connection.querySingleRow("SELECT m.title, n.summary FROM movies m JOIN movie_notes n ON n.movie_id = m.id WHERE m.id = 10") {
            assertEquals("Dune", getText(0)); assertEquals("Great", getText(1))
        }
        connection.querySingleRow("SELECT COUNT(*) FROM movie_genres WHERE movie_id = 10") { assertEquals(1, getLong(0)) }
        connection.prepare("PRAGMA foreign_key_check").use { assertFalse(it.step()) }
        connection.close()
    }

    @Test
    fun migrateAll_from1To4() = runTest {
        helper.createDatabase(1).apply {
            execSQL("INSERT INTO movies (id, title, overview, poster_url, rating, year, saved_at) VALUES (1, 'Dune', 'Sand', NULL, 8.1, '2021', 100)")
            execSQL("INSERT INTO movie_genres (id, movie_id, genre_id) VALUES (1, 1, 878)")
            execSQL("INSERT INTO movie_notes (movie_id, text, score) VALUES (1, 'Great' || char(10) || 'Loved it', 9)")
            close()
        }

        val connection = helper.runMigrationsAndValidate(4, listOf(MIGRATION_3_4))

        connection.querySingleRow(
            "SELECT m.title, m.release_year, m.is_favorite, n.summary, n.details, n.score " +
                    "FROM movies m JOIN movie_notes n ON n.movie_id = m.id WHERE m.id = 1"
        ) {
            assertEquals("Dune", getText(0)); assertEquals("2021", getText(1)); assertEquals(0, getLong(2))
            assertEquals("Great", getText(3)); assertEquals("Loved it", getText(4)); assertEquals(9, getLong(5))
        }
        connection.querySingleRow("SELECT genre_id FROM movie_genres WHERE movie_id = 1") { assertEquals(878, getLong(0)) }
        connection.close()
    }

    /** Падає, якщо MIGRATION_3_4 не зареєстрована в getRoomDatabase(). */
    @Test
    fun appConfiguration_opensVersion1Database() = runTest {
        helper.createDatabase(1).apply {
            execSQL("INSERT INTO movies (id, title, overview, poster_url, rating, year, saved_at) VALUES (1, 'Dune', 'Sand', NULL, 8.1, '2021', 100)")
            execSQL("INSERT INTO movie_notes (movie_id, text, score) VALUES (1, 'Great' || char(10) || 'Loved it', 9)")
            close()
        }

        val db = getRoomDatabase(Room.databaseBuilder<PopcornDatabase>(name = databasePath.toString()))
        val item = db.movieDao().observeMovieWithNote().first().single()
        assertEquals("Dune", item.movie.title)
        assertEquals("2021", item.movie.year)
        assertFalse(item.movie.isFavorite)
        assertEquals("Great\nLoved it", item.note?.fullText())
        assertEquals(9, item.note?.score)
        db.close()
    }
}

internal fun SQLiteConnection.querySingleRow(sql: String, block: SQLiteStatement.() -> Unit) {
    prepare(sql).use { statement ->
        assertTrue(statement.step(), "Очікувався рядок для: $sql")
        statement.block()
    }
}