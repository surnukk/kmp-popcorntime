package ua.morozova.popcorntime.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import ua.morozova.popcorntime.domain.movies.Movie
import ua.morozova.popcorntime.ui.components.BottomNavBar
import ua.morozova.popcorntime.ui.components.NAV_DISCOVER
import ua.morozova.popcorntime.ui.components.NAV_PROFILE
import ua.morozova.popcorntime.ui.components.NAV_TRACKING
import ua.morozova.popcorntime.ui.components.NAV_WATCHLIST
import ua.morozova.popcorntime.ui.components.SideNavRail

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel = koinViewModel()) {
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val user by viewModel.user.collectAsStateWithLifecycle()
    val selectedMovie by viewModel.selectedMovie.collectAsStateWithLifecycle()
    val wishlist by viewModel.wishlist.collectAsStateWithLifecycle()
    val savedMovies by viewModel.savedMovies.collectAsStateWithLifecycle()
    val reviews by viewModel.reviews.collectAsStateWithLifecycle()
    val movies = viewModel.movies.collectAsLazyPagingItems()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val genreFilter by viewModel.genreFilter.collectAsStateWithLifecycle()
    val savedSort by viewModel.savedSort.collectAsStateWithLifecycle()
    val details by viewModel.details.collectAsStateWithLifecycle()

    val cartoons by viewModel.cartoons.collectAsStateWithLifecycle()
    val series by viewModel.series.collectAsStateWithLifecycle()

    val navigator = rememberListDetailPaneScaffoldNavigator<Int>()
    val scope = rememberCoroutineScope()

    // 0 Discover (мережа), 1 Tracking, 2 Watchlist (БД), 3 Profile
    var tab by rememberSaveable { mutableIntStateOf(NAV_DISCOVER) }

    val reviewById = remember(reviews) { reviews.associateBy { it.movie.id } }
    // «у списку» = у бібліотеці, але ще без рецензії
    val wishlistOnly = remember(savedMovies, reviewById) {
        savedMovies.filter { it.id !in reviewById }
    }
    val genresById = remember(savedMovies) { savedMovies.associate { it.id to it.genreIds } }

    val isDetailOnly =
        navigator.scaffoldValue[ListDetailPaneScaffoldRole.List] == PaneAdaptedValue.Hidden
    val isWide = navigator.scaffoldDirective.maxHorizontalPartitions > 1

    val onNavClick: (Int) -> Unit = { index -> tab = index }

    val onMovieClick: (Movie) -> Unit = { movie ->
        viewModel.onMovieSelected(movie)
        scope.launch {
            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, movie.id)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            if (isWide) SideNavRail(onItemClick = onNavClick, selectedIndex = tab)

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                ListDetailPaneScaffold(
                    directive = navigator.scaffoldDirective,
                    value = navigator.scaffoldValue,
                    listPane = {
                        AnimatedPane {
                            val bottomPadding = if (isWide) 24.dp else 112.dp
                            when (tab) {
                                NAV_TRACKING -> TrackingPane(
                                    reviews = reviews,
                                    selectedId = selectedMovie?.id,
                                    onMovieClick = onMovieClick,
                                    bottomPadding = bottomPadding
                                )

                                NAV_WATCHLIST -> SavedMoviesPane(
                                    movies = savedMovies,
                                    selectedId = selectedMovie?.id,
                                    sort = savedSort,
                                    onSortChange = viewModel::onSavedSortChange,
                                    onMovieClick = onMovieClick,
                                    onToggleWishlist = viewModel::onWishlistToggle,
                                    bottomPadding = bottomPadding
                                )

                                NAV_PROFILE -> ProfilePane(
                                    user = user,
                                    reviews = reviews,
                                    wishlist = wishlistOnly,
                                    selectedId = selectedMovie?.id,
                                    onMovieClick = onMovieClick,
                                    onToggleWishlist = viewModel::onWishlistToggle,
                                    onLogout = viewModel::onLogoutClicked,
                                    genresById = genresById,
                                    bottomPadding = bottomPadding
                                )

                                else -> MovieListPane(
                                    userName = userName,
                                    movies = movies,
                                    selectedId = selectedMovie?.id,
                                    wishlist = wishlist,
                                    query = searchQuery,
                                    onQueryChange = viewModel::onSearchQueryChange,
                                    selectedGenre = genreFilter,
                                    onGenreSelected = viewModel::onGenreSelected,
                                    onToggleWishlist = viewModel::onWishlistToggle,
                                    onMovieClick = onMovieClick,
                                    cartoons = cartoons,
                                    series = series,
                                    onExploreCartoons = { viewModel.onGenreSelected(16) },
                                    bottomPadding = bottomPadding
                                )
                            }
                        }
                    },
                    detailPane = {
                        AnimatedPane {
                            MovieDetailPane(
                                movie = selectedMovie,
                                inWishlist = selectedMovie?.let { it.id in wishlist } ?: false,
                                onToggleWishlist = {
                                    selectedMovie?.let { viewModel.onWishlistToggle(it) }
                                },
                                review = selectedMovie?.let { reviewById[it.id] },
                                onSaveReview = { score, text ->
                                    selectedMovie?.let { viewModel.onSaveReview(it, score, text) }
                                },
                                onRemoveReview = {
                                    selectedMovie?.let { viewModel.onRemoveReview(it.id) }
                                },
                                details = details,
                                onSimilarClick = viewModel::onMovieSelected,
                                showBack = isDetailOnly,
                                onBack = { scope.launch { navigator.navigateBack() } }
                            )
                        }
                    }
                )

                if (!isWide && !isDetailOnly) {
                    BottomNavBar(
                        onItemClick = onNavClick,
                        selectedIndex = tab,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}