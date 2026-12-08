package ua.morozova.popcorntime.ui.home

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ua.morozova.popcorntime.domain.movies.Movie
import ua.morozova.popcorntime.domain.movies.MovieDetails
import ua.morozova.popcorntime.domain.movies.MoviesPage
import ua.morozova.popcorntime.domain.usecase.auth.GetCurrentUserUseCase
import ua.morozova.popcorntime.domain.usecase.auth.LogoutUseCase
import ua.morozova.popcorntime.domain.usecase.movies.GetMovieDetailsUseCase
import ua.morozova.popcorntime.domain.usecase.movies.GetMoviesPageUseCase
import ua.morozova.popcorntime.domain.usecase.movies.GetPopularSeriesUseCase
import ua.morozova.popcorntime.domain.usecase.movies.ObserveReviewsUseCase
import ua.morozova.popcorntime.domain.usecase.movies.ObserveSavedMovieIdsUseCase
import ua.morozova.popcorntime.domain.usecase.movies.ObserveSavedMoviesUseCase
import ua.morozova.popcorntime.domain.usecase.movies.RemoveReviewUseCase
import ua.morozova.popcorntime.domain.usecase.movies.SaveReviewUseCase
import ua.morozova.popcorntime.domain.usecase.movies.ToggleSavedMovieUseCase
import ua.morozova.popcorntime.fakes.FakeAuthRepository
import ua.morozova.popcorntime.fakes.FakeMoviesRepository
import ua.morozova.popcorntime.fakes.FakeProfileRepository
import ua.morozova.popcorntime.fakes.FakeSavedMoviesRepository
import ua.morozova.popcorntime.fakes.testMovie
import ua.morozova.popcorntime.ui.components.SavedSort
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val sampleDetails = MovieDetails(
        runtimeMinutes = 120,
        certification = "PG-13",
        trailerUrl = null,
        providers = listOf("Netflix"),
        cast = emptyList(),
        reviews = emptyList(),
        similar = emptyList()
    )

    private fun createViewModel(
        movies: FakeMoviesRepository = FakeMoviesRepository(),
        saved: FakeSavedMoviesRepository = FakeSavedMoviesRepository(),
        profile: FakeProfileRepository = FakeProfileRepository(),
        auth: FakeAuthRepository = FakeAuthRepository()
    ) = HomeViewModel(
        getCurrentUser = GetCurrentUserUseCase(profile),
        logoutUseCase = LogoutUseCase(auth),
        getMoviesPage = GetMoviesPageUseCase(movies),
        getMovieDetails = GetMovieDetailsUseCase(movies),
        getPopularSeries = GetPopularSeriesUseCase(movies), // SERIES: видали, якщо немає серіалів
        observeSavedIds = ObserveSavedMovieIdsUseCase(saved),
        observeSavedMovies = ObserveSavedMoviesUseCase(saved),
        observeReviews = ObserveReviewsUseCase(saved),
        toggleSavedMovie = ToggleSavedMovieUseCase(saved),
        saveReview = SaveReviewUseCase(saved),
        removeReview = RemoveReviewUseCase(saved)
    )

    // ---------- користувач ----------

    @Test
    fun init_loadsUserFirstName() {
        val vm = createViewModel()
        assertEquals("Emily", vm.userName.value)
        assertEquals("emilys", vm.user.value?.username)
    }

    @Test
    fun init_whenProfileFails_userStaysNull() {
        val vm = createViewModel(profile = FakeProfileRepository(Result.failure(RuntimeException())))
        assertNull(vm.userName.value)
        assertNull(vm.user.value)
    }

    @Test
    fun logout_callsRepository() {
        val auth = FakeAuthRepository()
        createViewModel(auth = auth).onLogoutClicked()
        assertEquals(1, auth.logoutCalls)
    }

    // ---------- збережені фільми ----------

    @Test
    fun wishlistToggle_addsAndRemovesMovie() {
        val vm = createViewModel()
        val movie = testMovie(1)

        vm.onWishlistToggle(movie)
        assertEquals(setOf(1), vm.wishlist.value)

        vm.onWishlistToggle(movie)
        assertTrue(vm.wishlist.value.isEmpty())
    }

    @Test
    fun saveReview_addsReviewAndPutsMovieIntoLibrary() {
        val vm = createViewModel()
        val movie = testMovie(5)

        vm.onSaveReview(movie, 8, "Great")

        assertEquals(setOf(5), vm.wishlist.value)
        val review = vm.reviews.value.single()
        assertEquals(5, review.movie.id)
        assertEquals(8, review.score)
        assertEquals("Great", review.text)
    }

    @Test
    fun removeReview_removesOnlyReview() {
        val vm = createViewModel()
        val movie = testMovie(5)
        vm.onSaveReview(movie, 8, "Great")

        vm.onRemoveReview(5)

        assertTrue(vm.reviews.value.isEmpty())
        assertEquals(setOf(5), vm.wishlist.value)
    }

    // ---------- вибраний фільм і деталі ----------

    @Test
    fun onMovieSelected_updatesSelectedMovie() {
        val vm = createViewModel()
        assertNull(vm.selectedMovie.value)

        vm.onMovieSelected(testMovie(3))

        assertEquals(3, vm.selectedMovie.value?.id)
    }

    @Test
    fun details_areLoadedForSelectedMovie() = runTest {
        val repo = FakeMoviesRepository().apply { detailsResult = Result.success(sampleDetails) }
        val vm = createViewModel(movies = repo)

        var latest: MovieDetails? = null
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.details.collect { latest = it }
        }
        assertNull(latest)

        vm.onMovieSelected(testMovie(1))

        assertEquals(sampleDetails, latest)
    }

    @Test
    fun details_areNullWhenLoadingFails() = runTest {
        val vm = createViewModel(movies = FakeMoviesRepository()) // за замовчуванням помилка

        var latest: MovieDetails? = sampleDetails
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.details.collect { latest = it }
        }
        vm.onMovieSelected(testMovie(1))

        assertNull(latest)
    }

    // ---------- пошук, жанр, сортування ----------

    @Test
    fun searchQueryAndGenre_areKeptInState() {
        val vm = createViewModel()

        vm.onSearchQueryChange("dune")
        vm.onGenreSelected(878)
        assertEquals("dune", vm.searchQuery.value)
        assertEquals(878, vm.genreFilter.value)

        vm.onGenreSelected(null)
        assertNull(vm.genreFilter.value)
    }

    @Test
    fun savedMovies_followSelectedSort() = runTest {
        val saved = FakeSavedMoviesRepository(
            listOf( // порядок як у БД: нові першими
                testMovie(1, title = "Mike", rating = 6.0),
                testMovie(2, title = "Zeta", rating = 9.0),
                testMovie(3, title = "Alpha", rating = 7.5)
            )
        )
        val vm = createViewModel(saved = saved)

        var latest: List<Movie> = emptyList()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.savedMovies.collect { latest = it }
        }

        assertEquals(listOf(1, 2, 3), latest.map { it.id })   // NEWEST

        vm.onSavedSortChange(SavedSort.OLDEST)
        assertEquals(listOf(3, 2, 1), latest.map { it.id })

        vm.onSavedSortChange(SavedSort.RATING)
        assertEquals(listOf(2, 3, 1), latest.map { it.id })

        vm.onSavedSortChange(SavedSort.TITLE)
        assertEquals(listOf(3, 1, 2), latest.map { it.id })
    }

    // ---------- мультфільми на головній (SERIES / cartoons) ----------

    @Test
    fun init_loadsCartoonsByAnimationGenre() {
        val repo = FakeMoviesRepository().apply {
            pageResult = Result.success(
                MoviesPage(listOf(testMovie(1, genreIds = listOf(16)), testMovie(2)), total = 2, hasMore = false)
            )
        }
        val vm = createViewModel(movies = repo)

        assertTrue(repo.pageRequests.contains(Triple(1, "", 16)))
        assertEquals(listOf(1, 2), vm.cartoons.value.map { it.id })
    }
}