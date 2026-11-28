package ua.morozova.popcorntime.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.morozova.popcorntime.domain.movies.Movie
import ua.morozova.popcorntime.domain.usecase.auth.GetCurrentUserUseCase
import ua.morozova.popcorntime.domain.usecase.auth.LogoutUseCase
import ua.morozova.popcorntime.domain.usecase.movies.GetMoviesPageUseCase

class HomeViewModel(
    getCurrentUser: GetCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val getMoviesPage: GetMoviesPageUseCase
) : ViewModel() {

    private val _userName = MutableStateFlow<String?>(null)
    val userName: StateFlow<String?> = _userName.asStateFlow()

    private val _selectedMovie = MutableStateFlow<Movie?>(null)
    val selectedMovie: StateFlow<Movie?> = _selectedMovie.asStateFlow()

    private val _wishlist = MutableStateFlow<Set<Int>>(emptySet())
    val wishlist: StateFlow<Set<Int>> = _wishlist.asStateFlow()

    fun onWishlistToggle(movieId: Int) {
        _wishlist.update { if (movieId in it) it - movieId else it + movieId }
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
            getCurrentUser().onSuccess { _userName.value = it.firstName }
        }
    }

    fun onLogoutClicked() = logoutUseCase()

    private companion object {
        const val PAGE_SIZE = 20
    }
}