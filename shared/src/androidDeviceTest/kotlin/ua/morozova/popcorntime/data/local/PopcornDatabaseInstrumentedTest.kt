package ua.morozova.popcorntime.data.local

import android.content.Context
import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ua.morozova.popcorntime.data.local.dao.MovieDao
import ua.morozova.popcorntime.data.local.entity.MovieEntity
import ua.morozova.popcorntime.data.local.entity.MovieGenreEntity
import ua.morozova.popcorntime.data.local.entity.MovieNoteEntity
import ua.morozova.popcorntime.data.movies.AppSavedMoviesRepository
import ua.morozova.popcorntime.domain.movies.Movie
import java.io.File

@RunWith(AndroidJUnit4::class)
class PopcornDatabaseInstrumentedTest {

    private lateinit var db: PopcornDatabase
    private lateinit var dao: MovieDao
    private lateinit var dbFile: File

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        dbFile = context.getDatabasePath("popcorn-instrumented-test.db")
        deleteDbFiles()
        // та сама функція, що й у застосунку: драйвер, міграції, Dispatchers.IO
        db = getRoomDatabase(
            Room.databaseBuilder<PopcornDatabase>(context = context, name = dbFile.absolutePath)
        )
        dao = db.movieDao()
    }

    @After
    fun tearDown() {
        db.close()
        deleteDbFiles()
    }

    private fun deleteDbFiles() {
        listOf("", "-wal", "-shm", "-journal").forEach { File(dbFile.path + it).delete() }
    }

    private fun movie(id: Int, title: String = "Movie $id", savedAt: Long = id.toLong()) = MovieEntity(
        id = id, title = title, overview = "overview", posterUrl = null,
        rating = 7.5, year = "2020", savedAt = savedAt
    )

    private fun genres(movieId: Int, vararg ids: Int) =
        ids.map { MovieGenreEntity(movieId = movieId, genreId = it) }

    // ---------- DAO ----------

    @Test
    fun saveWithGenres_storesMovieAndItsGenres() = runBlocking<Unit> {
        dao.saveWithGenres(movie(1), genres(1, 28, 12))

        val result = dao.observeMovieWithGenresList().first()
        assertEquals(1, result.size)
        assertEquals("Movie 1", result[0].movie.title)
        assertEquals(setOf(28, 12), result[0].genres.map { it.genreId }.toSet())
    }

    @Test
    fun insert_sameIdTwice_keepsFirstMovie() = runBlocking<Unit> {
        dao.insert(movie(1, title = "First"))
        dao.insert(movie(1, title = "Second"))

        val all = dao.observeAll().first()
        assertEquals(1, all.size)
        assertEquals("First", all[0].title)
    }

    @Test
    fun exists_reflectsInsertAndDelete() = runBlocking<Unit> {
        assertEquals(false, dao.exists(1))
        dao.insert(movie(1))
        assertEquals(true, dao.exists(1))
        dao.deleteById(1)
        assertEquals(false, dao.exists(1))
    }

    @Test
    fun observeIds_returnsAllSavedIds() = runBlocking<Unit> {
        dao.insert(movie(1))
        dao.insert(movie(2))

        assertEquals(setOf(1, 2), dao.observeIds().first().toSet())
    }

    @Test
    fun observeAll_isSortedBySavedAtDescending() = runBlocking<Unit> {
        dao.insert(movie(1, savedAt = 100))
        dao.insert(movie(2, savedAt = 300))
        dao.insert(movie(3, savedAt = 200))

        assertEquals(listOf(2, 3, 1), dao.observeAll().first().map { it.id })
    }

    @Test
    fun deleteById_cascadesToGenresAndNote() = runBlocking<Unit> {
        dao.saveReview(movie(1), genres(1, 28), MovieNoteEntity(1, "Great", null, 9))
        assertEquals(1, db.movieGenreDao().observeAll().first().size)
        assertEquals(1, db.movieNoteDao().observeAll().first().size)

        dao.deleteById(1)

        assertTrue(dao.observeAll().first().isEmpty())
        assertTrue(db.movieGenreDao().observeAll().first().isEmpty())
        assertTrue(db.movieNoteDao().observeAll().first().isEmpty())
    }

    @Test
    fun saveReview_addsMovieWhenMissing() = runBlocking<Unit> {
        dao.saveReview(movie(1), genres(1, 18), MovieNoteEntity(1, "Nice", "details", 8))

        val item = dao.observeMovieWithNote().first().single()
        assertEquals(1, item.movie.id)
        assertEquals("Nice", item.note?.summary)
        assertEquals("details", item.note?.details)
        assertEquals(8, item.note?.score)
    }

    @Test
    fun saveReview_forSavedMovie_doesNotDuplicateGenres() = runBlocking<Unit> {
        dao.saveWithGenres(movie(1), genres(1, 28, 12))

        dao.saveReview(movie(1), genres(1, 28, 12), MovieNoteEntity(1, "Nice", null, 8))

        assertEquals(2, db.movieGenreDao().observeAll().first().size)
    }

    @Test
    fun saveReview_twice_replacesNote() = runBlocking<Unit> {
        dao.saveReview(movie(1), emptyList(), MovieNoteEntity(1, "First", null, 5))
        dao.saveReview(movie(1), emptyList(), MovieNoteEntity(1, "Second", null, 10))

        val notes = db.movieNoteDao().observeAll().first()
        assertEquals(1, notes.size)
        assertEquals("Second", notes[0].summary)
        assertEquals(10, notes[0].score)
    }

    @Test
    fun deleteNote_keepsMovie() = runBlocking<Unit> {
        dao.saveReview(movie(1), emptyList(), MovieNoteEntity(1, "Nice", null, 8))

        dao.deleteNote(1)

        val item = dao.observeMovieWithNote().first().single()
        assertEquals(1, item.movie.id)
        assertNull(item.note)
    }

    @Test
    fun newMovie_hasDefaultIsFavoriteFalse() = runBlocking<Unit> {
        dao.insert(movie(1))
        assertEquals(false, dao.observeAll().first().single().isFavorite)
    }

    // ---------- репозиторій поверх реальної БД (перевіряє й мапери сутностей) ----------

    private val sample = Movie(
        id = 42, title = "Interstellar", overview = "Space", posterUrl = "https://img/p.jpg",
        rating = 8.7, year = "2014", genreIds = listOf(12, 18, 878)
    )

    @Test
    fun repository_toggleSaved_savesThenRemoves() = runBlocking<Unit> {
        val repository = AppSavedMoviesRepository(dao)

        repository.toggleSaved(sample)

        assertEquals(setOf(42), repository.observeSavedIds().first())
        val saved = repository.observeSavedMovies().first().single()
        assertEquals(sample.copy(genreIds = emptyList()), saved.copy(genreIds = emptyList()))
        assertEquals(setOf(12, 18, 878), saved.genreIds.toSet())

        repository.toggleSaved(sample)

        assertTrue(repository.observeSavedIds().first().isEmpty())
        assertTrue(db.movieGenreDao().observeAll().first().isEmpty())
    }

    @Test
    fun repository_saveReview_keepsMultilineTextAndSavesMovie() = runBlocking<Unit> {
        val repository = AppSavedMoviesRepository(dao)

        repository.saveReview(sample, score = 9, text = "Headline\nLong text")

        assertEquals(setOf(42), repository.observeSavedIds().first())
        val review = repository.observeReviews().first().single()
        assertEquals(42, review.movie.id)
        assertEquals(9, review.score)
        assertEquals("Headline\nLong text", review.text)
    }

    @Test
    fun repository_observeReviews_ignoresMoviesWithoutNote() = runBlocking<Unit> {
        val repository = AppSavedMoviesRepository(dao)

        repository.toggleSaved(sample)

        assertTrue(repository.observeReviews().first().isEmpty())
    }

    @Test
    fun repository_removeReview_keepsMovieInLibrary() = runBlocking<Unit> {
        val repository = AppSavedMoviesRepository(dao)
        repository.saveReview(sample, 9, "Great")

        repository.removeReview(42)

        assertTrue(repository.observeReviews().first().isEmpty())
        assertEquals(setOf(42), repository.observeSavedIds().first())
    }

    @Test
    fun repository_unsavingMovie_removesItsReviewToo() = runBlocking<Unit> {
        val repository = AppSavedMoviesRepository(dao)
        repository.saveReview(sample, 9, "Great")

        repository.toggleSaved(sample) // фільм уже в бібліотеці -> видаляється

        assertTrue(repository.observeSavedIds().first().isEmpty())
        assertTrue(repository.observeReviews().first().isEmpty())
    }
}