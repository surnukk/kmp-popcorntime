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
}

internal fun SQLiteConnection.querySingleRow(sql: String, block: SQLiteStatement.() -> Unit) {
    prepare(sql).use { statement ->
        assertTrue(statement.step(), "Очікувався рядок для: $sql")
        statement.block()
    }
}