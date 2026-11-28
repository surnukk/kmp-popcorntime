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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import ua.morozova.popcorntime.ui.components.BottomNavBar
import ua.morozova.popcorntime.ui.components.MovieDetailPane
import ua.morozova.popcorntime.ui.components.SideNavRail

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel = koinViewModel()) {
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val selectedMovie by viewModel.selectedMovie.collectAsStateWithLifecycle()
    val wishlist by viewModel.wishlist.collectAsStateWithLifecycle()
    val movies = viewModel.movies.collectAsLazyPagingItems()

    val navigator = rememberListDetailPaneScaffoldNavigator<Int>()
    val scope = rememberCoroutineScope()

    val isDetailOnly =
        navigator.scaffoldValue[ListDetailPaneScaffoldRole.List] == PaneAdaptedValue.Hidden
    val isWide = navigator.scaffoldDirective.maxHorizontalPartitions > 1

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            if (isWide) SideNavRail(onProfileClick = viewModel::onLogoutClicked)

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                ListDetailPaneScaffold(
                    directive = navigator.scaffoldDirective,
                    value = navigator.scaffoldValue,
                    listPane = {
                        AnimatedPane {
                            MovieListPane(
                                userName = userName,
                                movies = movies,
                                selectedId = selectedMovie?.id,
                                wishlist = wishlist,
                                onToggleWishlist = viewModel::onWishlistToggle,
                                onMovieClick = { movie ->
                                    viewModel.onMovieSelected(movie)
                                    scope.launch {
                                        navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, movie.id)
                                    }
                                },
                                bottomPadding = if (isWide) 24.dp else 112.dp
                            )
                        }
                    },
                    detailPane = {
                        AnimatedPane {
                            MovieDetailPane(
                                movie = selectedMovie,
                                inWishlist = selectedMovie?.let { it.id in wishlist } ?: false,
                                onToggleWishlist = {
                                    selectedMovie?.let { viewModel.onWishlistToggle(it.id) }
                                },
                                showBack = isDetailOnly,
                                onBack = { scope.launch { navigator.navigateBack() } }
                            )
                        }
                    }
                )

                if (!isWide && !isDetailOnly) {
                    BottomNavBar(
                        onProfileClick = viewModel::onLogoutClicked,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}