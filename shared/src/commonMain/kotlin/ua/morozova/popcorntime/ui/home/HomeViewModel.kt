package ua.morozova.popcorntime.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.morozova.popcorntime.domain.movies.Movie
import ua.morozova.popcorntime.domain.movies.MovieDetails
import ua.morozova.popcorntime.domain.movies.MovieReview
import ua.morozova.popcorntime.domain.profile.User
import ua.morozova.popcorntime.domain.usecase.auth.GetCurrentUserUseCase
import ua.morozova.popcorntime.domain.usecase.auth.LogoutUseCase
import ua.morozova.popcorntime.domain.usecase.movies.GetMovieDetailsUseCase
import ua.morozova.popcorntime.domain.usecase.movies.GetMoviesPageUseCase
import ua.morozova.popcorntime.domain.usecase.movies.ObserveReviewsUseCase
import ua.morozova.popcorntime.domain.usecase.movies.ObserveSavedMovieIdsUseCase
import ua.morozova.popcorntime.domain.usecase.movies.ObserveSavedMoviesUseCase
import ua.morozova.popcorntime.domain.usecase.movies.RemoveReviewUseCase
import ua.morozova.popcorntime.domain.usecase.movies.SaveReviewUseCase
import ua.morozova.popcorntime.domain.usecase.movies.ToggleSavedMovieUseCase
import ua.morozova.popcorntime.ui.components.SavedSort
import ua.morozova.popcorntime.domain.movies.Series
import ua.morozova.popcorntime.domain.usecase.movies.GetPopularSeriesUseCase

class HomeViewModel(
    getCurrentUser: GetCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val getMoviesPage: GetMoviesPageUseCase,
    private val getMovieDetails: GetMovieDetailsUseCase,
    private val getPopularSeries: GetPopularSeriesUseCase,
    observeSavedIds: ObserveSavedMovieIdsUseCase,
    observeSavedMovies: ObserveSavedMoviesUseCase,
    observeReviews: ObserveReviewsUseCase,
    private val toggleSavedMovie: ToggleSavedMovieUseCase,
    private val saveReview: SaveReviewUseCase,
    private val removeReview: RemoveReviewUseCase
) : ViewModel() {

    private val _userName = MutableStateFlow<String?>(null)
    val userName: StateFlow<String?> = _userName.asStateFlow()

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _selectedMovie = MutableStateFlow<Movie?>(null)
    val selectedMovie: StateFlow<Movie?> = _selectedMovie.asStateFlow()

    // ---------- пошук і фільтр жанру ----------
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _genreFilter = MutableStateFlow<Int?>(null)
    val genreFilter: StateFlow<Int?> = _genreFilter.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onGenreSelected(genreId: Int?) {
        _genreFilter.value = genreId
    }

    // ---------- сортування збережених ----------
    private val _savedSort = MutableStateFlow(SavedSort.NEWEST)
    val savedSort: StateFlow<SavedSort> = _savedSort.asStateFlow()

    // ---------- блоки головної: мультфільми та серіали з TMDB ----------
    private val _cartoons = MutableStateFlow<List<Movie>>(emptyList())
    val cartoons: StateFlow<List<Movie>> = _cartoons.asStateFlow()

    private val _series = MutableStateFlow<List<Series>>(emptyList())
    val series: StateFlow<List<Series>> = _series.asStateFlow()

    fun onSavedSortChange(sort: SavedSort) {
        _savedSort.value = sort
    }

    // id фільмів у бібліотеці (закладка заповнена/контурна)
    val wishlist: StateFlow<Set<Int>> = observeSavedIds()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    // уся бібліотека (з жанрами) — сторінка Watchlist, з урахуванням сортування
    val savedMovies: StateFlow<List<Movie>> =
        combine(observeSavedMovies(), _savedSort) { list, sort -> sort.apply(list) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // переглянуті фільми з оцінкою й нотаткою (1:1) — Tracking і Profile
    val reviews: StateFlow<List<MovieReview>> = observeReviews()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // ---------- деталі вибраного фільму з TMDB ----------
    // null = ще вантажиться (або сталася помилка)
    @OptIn(ExperimentalCoroutinesApi::class)
    val details: StateFlow<MovieDetails?> = _selectedMovie
        .flatMapLatest { movie ->
            if (movie == null) {
                flowOf<MovieDetails?>(null)
            } else {
                flow<MovieDetails?> {
                    emit(null)
                    emit(getMovieDetails(movie.id).getOrNull())
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onWishlistToggle(movie: Movie) {
        viewModelScope.launch { toggleSavedMovie(movie) }
    }

    fun onSaveReview(movie: Movie, score: Int?, text: String) {
        viewModelScope.launch { saveReview(movie, score, text) }
    }

    fun onRemoveReview(movieId: Int) {
        viewModelScope.launch { removeReview(movieId) }
    }

    fun onMovieSelected(movie: Movie) {
        _selectedMovie.value = movie
    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val movies: Flow<PagingData<Movie>> = combine(
        // порожній запит — без затримки, текст — з debounce 400 мс
        _searchQuery
            .debounce { if (it.isBlank()) 0L else 400L }
            .map { it.trim() }
            .distinctUntilChanged(),
        _genreFilter
    ) { query, genre -> query to genre }
        .flatMapLatest { (query, genre) ->
            Pager(
                config = PagingConfig(
                    pageSize = PAGE_SIZE,
                    initialLoadSize = PAGE_SIZE,
                    prefetchDistance = 5,
                    enablePlaceholders = false
                ),
                pagingSourceFactory = { MoviesPagingSource(getMoviesPage, query, genre) }
            ).flow.map { data ->
                // search/movie не вміє фільтрувати за жанром — фільтруємо на клієнті
                if (query.isNotEmpty() && genre != null) {
                    data.filter { genre in it.genreIds }
                } else {
                    data
                }
            }
        }
        .cachedIn(viewModelScope)

    init {
        viewModelScope.launch {
            getCurrentUser().onSuccess {
                _user.value = it
                _userName.value = it.firstName
            }
        }
        viewModelScope.launch {
            getMoviesPage(1, "", ANIMATION_GENRE_ID).onSuccess { _cartoons.value = it.items.take(10) }
        }
        viewModelScope.launch {
            getPopularSeries().onSuccess { _series.value = it.take(4) }
        }
    }

    fun onLogoutClicked() = logoutUseCase()

    private companion object {
        const val PAGE_SIZE = 20
        const val ANIMATION_GENRE_ID = 16
    }
}