package ua.morozova.popcorntime.data.local

import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/** 2 -> 3: для Room перейменування виглядає як «видалити + додати», тому потрібна підказка. */
@RenameColumn(tableName = "movies", fromColumnName = "year", toColumnName = "release_year")
class Migration2To3 : AutoMigrationSpec

val MIGRATION_3_4 = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `movie_notes_new` (`movie_id` INTEGER NOT NULL, " +
                    "`summary` TEXT NOT NULL, `details` TEXT, `score` INTEGER, PRIMARY KEY(`movie_id`), " +
                    "FOREIGN KEY(`movie_id`) REFERENCES `movies`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
        )
        connection.execSQL(
            "INSERT INTO `movie_notes_new` (`movie_id`, `summary`, `details`, `score`) " +
                    "SELECT `movie_id`, " +
                    "CASE WHEN instr(`text`, char(10)) > 0 " +
                    "THEN substr(`text`, 1, instr(`text`, char(10)) - 1) ELSE `text` END, " +
                    "CASE WHEN instr(`text`, char(10)) > 0 " +
                    "THEN substr(`text`, instr(`text`, char(10)) + 1) ELSE NULL END, " +
                    "`score` FROM `movie_notes`"
        )
        connection.execSQL("DROP TABLE `movie_notes`")
        connection.execSQL("ALTER TABLE `movie_notes_new` RENAME TO `movie_notes`")
    }
}