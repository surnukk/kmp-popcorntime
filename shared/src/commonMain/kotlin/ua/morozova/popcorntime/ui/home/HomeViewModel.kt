package ua.morozova.popcorntime.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.morozova.popcorntime.domain.movies.Movie
import ua.morozova.popcorntime.domain.movies.MovieReview
import ua.morozova.popcorntime.domain.profile.User
import ua.morozova.popcorntime.domain.usecase.auth.GetCurrentUserUseCase
import ua.morozova.popcorntime.domain.usecase.auth.LogoutUseCase
import ua.morozova.popcorntime.domain.usecase.movies.GetMoviesPageUseCase
import ua.morozova.popcorntime.domain.usecase.movies.ObserveReviewsUseCase
import ua.morozova.popcorntime.domain.usecase.movies.ObserveSavedMovieIdsUseCase
import ua.morozova.popcorntime.domain.usecase.movies.ObserveSavedMoviesUseCase
import ua.morozova.popcorntime.domain.usecase.movies.RemoveReviewUseCase
import ua.morozova.popcorntime.domain.usecase.movies.SaveReviewUseCase
import ua.morozova.popcorntime.domain.usecase.movies.ToggleSavedMovieUseCase

class HomeViewModel(
    getCurrentUser: GetCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val getMoviesPage: GetMoviesPageUseCase,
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

    // id фільмів у бібліотеці (закладка заповнена/контурна)
    val wishlist: StateFlow<Set<Int>> = observeSavedIds()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    // уся бібліотека (з жанрами) — сторінка Watchlist
    val savedMovies: StateFlow<List<Movie>> = observeSavedMovies()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // переглянуті фільми з оцінкою й нотаткою (1:1) — Tracking і Profile
    val reviews: StateFlow<List<MovieReview>> = observeReviews()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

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

    val movies: Flow<PagingData<Movie>> = Pager(
        config = PagingConfig(
            pageSize = PAGE_SIZE,
            initialLoadSize = PAGE_SIZE,
            prefetchDistance = 5,
            enablePlaceholders = false
        ),
        pagingSourceFactory = { MoviesPagingSource(getMoviesPage) }
    ).flow.cachedIn(viewModelScope)

    init {
        viewModelScope.launch {
            getCurrentUser().onSuccess {
                _user.value = it
                _userName.value = it.firstName
            }
        }
    }

    fun onLogoutClicked() = logoutUseCase()

    private companion object {
        const val PAGE_SIZE = 20
    }
}