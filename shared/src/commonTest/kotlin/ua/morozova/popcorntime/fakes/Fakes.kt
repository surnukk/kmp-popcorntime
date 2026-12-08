package ua.morozova.popcorntime.fakes

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import ua.morozova.popcorntime.domain.OnboardingRepository
import ua.morozova.popcorntime.domain.auth.AuthRepository
import ua.morozova.popcorntime.domain.movies.Movie
import ua.morozova.popcorntime.domain.movies.MovieDetails
import ua.morozova.popcorntime.domain.movies.MovieReview
import ua.morozova.popcorntime.domain.movies.MoviesPage
import ua.morozova.popcorntime.domain.movies.MoviesRepository
import ua.morozova.popcorntime.domain.movies.SavedMoviesRepository
import ua.morozova.popcorntime.domain.movies.Series
import ua.morozova.popcorntime.domain.profile.ProfileRepository
import ua.morozova.popcorntime.domain.profile.User

// ---------- тестові дані ----------

fun testMovie(
    id: Int,
    title: String = "Movie $id",
    rating: Double = 7.0,
    genreIds: List<Int> = emptyList()
) = Movie(
    id = id,
    title = title,
    overview = "Overview $id",
    posterUrl = null,
    rating = rating,
    year = "2020",
    genreIds = genreIds
)

val testUser = User(
    id = 1,
    username = "emilys",
    firstName = "Emily",
    lastName = "Johnson",
    email = "emily@example.com"
)

// ---------- fake-репозиторії ----------

class FakeAuthRepository(
    var loginResult: Result<Unit> = Result.success(Unit)
) : AuthRepository {
    private val _isLoggedIn = MutableStateFlow(false)
    override val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    var loginCalls = 0
    var logoutCalls = 0
    var lastUsername: String? = null
    var lastPassword: String? = null

    fun setLoggedIn(value: Boolean) {
        _isLoggedIn.value = value
    }

    override suspend fun login(username: String, password: String): Result<Unit> {
        loginCalls++
        lastUsername = username
        lastPassword = password
        if (loginResult.isSuccess) _isLoggedIn.value = true
        return loginResult
    }

    override fun logout() {
        logoutCalls++
        _isLoggedIn.value = false
    }
}

class FakeOnboardingRepository(var completed: Boolean = false) : OnboardingRepository {
    override fun isOnboardingCompleted(): Boolean = completed
    override fun setOnboardingCompleted(completed: Boolean) {
        this.completed = completed
    }
}

class FakeProfileRepository(
    var result: Result<User> = Result.success(testUser)
) : ProfileRepository {
    override suspend fun getCurrentUser(): Result<User> = result
}

class FakeMoviesRepository : MoviesRepository {
    var pageResult: Result<MoviesPage> = Result.success(MoviesPage(emptyList(), 0, false))
    var detailsResult: Result<MovieDetails> = Result.failure(IllegalStateException("no details"))
    var seriesResult: Result<List<Series>> = Result.success(emptyList()) // SERIES

    /** Усі запити списку: (сторінка, пошуковий запит, жанр). */
    val pageRequests = mutableListOf<Triple<Int, String, Int?>>()

    override suspend fun getMovies(page: Int, query: String, genreId: Int?): Result<MoviesPage> {
        pageRequests += Triple(page, query, genreId)
        return pageResult
    }

    override suspend fun getMovieDetails(id: Int): Result<MovieDetails> = detailsResult

    override suspend fun getPopularSeries(): Result<List<Series>> = seriesResult // SERIES
}

/** Імітує БД: список «нові першими», видалення фільму прибирає і його рецензію (як CASCADE). */
class FakeSavedMoviesRepository(initial: List<Movie> = emptyList()) : SavedMoviesRepository {
    private val movies = MutableStateFlow(initial)
    private val reviews = MutableStateFlow<List<MovieReview>>(emptyList())

    override fun observeSavedMovies(): Flow<List<Movie>> = movies

    override fun observeSavedIds(): Flow<Set<Int>> =
        movies.map { list -> list.map { it.id }.toSet() }

    override suspend fun toggleSaved(movie: Movie) {
        if (movies.value.any { it.id == movie.id }) {
            movies.value = movies.value.filterNot { it.id == movie.id }
            reviews.value = reviews.value.filterNot { it.movie.id == movie.id }
        } else {
            movies.value = listOf(movie) + movies.value
        }
    }

    override fun observeReviews(): Flow<List<MovieReview>> = reviews

    override suspend fun saveReview(movie: Movie, score: Int?, text: String) {
        if (movies.value.none { it.id == movie.id }) {
            movies.value = listOf(movie) + movies.value
        }
        reviews.value = reviews.value.filterNot { it.movie.id == movie.id } +
                MovieReview(movie, score, text)
    }

    override suspend fun removeReview(movieId: Int) {
        reviews.value = reviews.value.filterNot { it.movie.id == movieId }
    }
}