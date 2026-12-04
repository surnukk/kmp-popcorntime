package ua.morozova.popcorntime.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import org.jetbrains.compose.resources.stringResource
import popcorntime.shared.generated.resources.*
import ua.morozova.popcorntime.domain.movies.Movie
import ua.morozova.popcorntime.domain.movies.Series
import ua.morozova.popcorntime.ui.components.*

private const val TRENDING_START = 1
private const val TRENDING_COUNT = 8

@Composable
fun MovieListPane(
    userName: String?,
    movies: LazyPagingItems<Movie>,
    selectedId: Int?,
    wishlist: Set<Int>,
    cartoons: List<Movie>,
    series: List<Series>,
    onExploreCartoons: () -> Unit,
    query: String,
    onQueryChange: (String) -> Unit,
    selectedGenre: Int?,
    onGenreSelected: (Int?) -> Unit,
    onMovieClick: (Movie) -> Unit,
    onToggleWishlist: (Movie) -> Unit,
    modifier: Modifier = Modifier,
    bottomPadding: Dp = 24.dp
) {
    val refresh = movies.loadState.refresh
    var searchOpen by rememberSaveable { mutableStateOf(query.isNotEmpty()) }
    // є пошук або жанр -> простий список результатів замість «вітрини»
    val filtering = query.isNotBlank() || selectedGenre != null

    Column(modifier = modifier.fillMaxSize()) {
        HomeTopBar(
            onRefresh = movies::refresh,
            onSearchClick = {
                if (searchOpen) onQueryChange("")
                searchOpen = !searchOpen
            }
        )

        if (searchOpen) {
            SearchField(
                query = query,
                onQueryChange = onQueryChange,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )
        }

        GenreChips(selected = selectedGenre, onSelected = onGenreSelected)

        if (refresh is LoadState.Loading && movies.itemCount > 0) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        when {
            refresh is LoadState.Loading && movies.itemCount == 0 -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            refresh is LoadState.Error && movies.itemCount == 0 -> {
                PagingError(
                    error = refresh.error,
                    onRetry = movies::retry,
                    modifier = Modifier.fillMaxSize()
                )
            }

            filtering -> MovieResults(
                movies = movies,
                selectedId = selectedId,
                wishlist = wishlist,
                onMovieClick = onMovieClick,
                onToggleWishlist = onToggleWishlist,
                bottomPadding = bottomPadding
            )

            else -> MovieList(
                userName = userName,
                movies = movies,
                selectedId = selectedId,
                wishlist = wishlist,
                cartoons = cartoons,
                series = series,
                onExploreCartoons = onExploreCartoons,
                onMovieClick = onMovieClick,
                onToggleWishlist = onToggleWishlist,
                bottomPadding = bottomPadding
            )
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.5f), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIcon(Res.drawable.ic_search, size = 20.dp, tint = colors.onSurfaceVariant)
        Spacer(Modifier.width(8.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = TextStyle(color = colors.onSurface, fontSize = 15.sp),
            cursorBrush = SolidColor(colors.primary),
            modifier = Modifier.weight(1f).focusRequester(focus),
            decorationBox = { inner ->
                Box {
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.home_search_hint),
                            color = colors.onSurfaceVariant,
                            fontSize = 15.sp
                        )
                    }
                    inner()
                }
            }
        )
        if (query.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onQueryChange("") }
                    .padding(4.dp)
            ) {
                AppIcon(Res.drawable.ic_close, size = 18.dp, tint = colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun GenreChips(selected: Int?, onSelected: (Int?) -> Unit) {
    val genres = remember { genreList() }
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "all") {
            FilterPill(
                text = stringResource(Res.string.home_genre_all),
                selected = selected == null,
                onClick = { onSelected(null) }
            )
        }
        items(count = genres.size, key = { genres[it].first }) { i ->
            val (id, name) = genres[i]
            FilterPill(
                text = name,
                selected = selected == id,
                // повторний тап по вибраному жанру знімає фільтр
                onClick = { onSelected(if (selected == id) null else id) }
            )
        }
    }
}

@Composable
private fun MovieResults(
    movies: LazyPagingItems<Movie>,
    selectedId: Int?,
    wishlist: Set<Int>,
    onMovieClick: (Movie) -> Unit,
    onToggleWishlist: (Movie) -> Unit,
    bottomPadding: Dp
) {
    if (movies.itemCount == 0) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(Res.string.home_no_results),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 15.sp
            )
        }
        return
    }

    val movieKey = movies.itemKey { it.id }
    val append = movies.loadState.append

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(count = movies.itemCount, key = { movieKey(it) }) { i ->
            movies[i]?.let { movie ->
                MovieRow(
                    movie = movie,
                    selected = movie.id == selectedId,
                    inWishlist = movie.id in wishlist,
                    onToggleWishlist = { onToggleWishlist(movie) },
                    onClick = { onMovieClick(movie) }
                )
            }
        }

        when (append) {
            is LoadState.Loading -> item(key = "append_loading") {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            is LoadState.Error -> item(key = "append_error") {
                PagingError(error = append.error, onRetry = movies::retry)
            }

            else -> Unit
        }
    }
}

@Composable
private fun MovieList(
    userName: String?,
    movies: LazyPagingItems<Movie>,
    selectedId: Int?,
    wishlist: Set<Int>,
    cartoons: List<Movie>,
    series: List<Series>,
    onExploreCartoons: () -> Unit,
    onMovieClick: (Movie) -> Unit,
    onToggleWishlist: (Movie) -> Unit,
    bottomPadding: Dp
) {
    val refresh = movies.loadState.refresh
    val append = movies.loadState.append

    val movieKey = movies.itemKey { it.id }
    val trendingCount = (movies.itemCount - TRENDING_START).coerceIn(0, TRENDING_COUNT)
    val tailStart = TRENDING_START + TRENDING_COUNT

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item(key = "header") { HomeHeader(userName) }

        if (refresh is LoadState.Error) {
            item(key = "refresh_error") {
                PagingError(error = refresh.error, onRetry = movies::retry)
            }
        }

        if (movies.itemCount > 0) {
            item(key = "spotlight") {
                movies[0]?.let { movie ->
                    SpotlightCard(
                        movie = movie,
                        inWishlist = movie.id in wishlist,
                        onToggleWishlist = { onToggleWishlist(movie) },
                        onClick = { onMovieClick(movie) }
                    )
                }
            }
        }

        if (trendingCount > 0) {
            item(key = "trending") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        icon = Res.drawable.ic_fire,
                        title = stringResource(Res.string.home_trending),
                        action = stringResource(Res.string.home_see_all)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(
                            count = trendingCount,
                            key = { movieKey(TRENDING_START + it) }
                        ) { i ->
                            movies[TRENDING_START + i]?.let { movie ->
                                TrendingCard(
                                    movie = movie,
                                    selected = movie.id == selectedId,
                                    inWishlist = movie.id in wishlist,
                                    onToggleWishlist = { onToggleWishlist(movie) },
                                    onClick = { onMovieClick(movie) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // ---------- мультфільми (реальні, жанр Animation з TMDB) ----------
        if (cartoons.isNotEmpty()) {
            item(key = "cartoons") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        icon = Res.drawable.ic_movie,
                        title = stringResource(Res.string.home_cartoons),
                        action = stringResource(Res.string.home_explore),
                        onActionClick = onExploreCartoons
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(count = cartoons.size, key = { cartoons[it].id }) { i ->
                            val movie = cartoons[i]
                            TrendingCard(
                                movie = movie,
                                selected = movie.id == selectedId,
                                inWishlist = movie.id in wishlist,
                                onToggleWishlist = { onToggleWishlist(movie) },
                                onClick = { onMovieClick(movie) }
                            )
                        }
                    }
                }
            }
        }

        // ---------- серіали (реальні, tv/popular з TMDB) ----------
        if (series.isNotEmpty()) {
            item(key = "series") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        icon = Res.drawable.ic_tv,
                        title = stringResource(Res.string.home_series)
                    )
                    series.forEach { SeriesRow(it) }
                }
            }
        }

        if (movies.itemCount > tailStart) {
            item(key = "more_title") {
                SectionHeader(
                    icon = Res.drawable.ic_movie,
                    title = stringResource(Res.string.home_more)
                )
            }
        }

        items(
            count = (movies.itemCount - tailStart).coerceAtLeast(0),
            key = { movieKey(tailStart + it) }
        ) { i ->
            movies[tailStart + i]?.let { movie ->
                MovieRow(
                    movie = movie,
                    selected = movie.id == selectedId,
                    inWishlist = movie.id in wishlist,
                    onToggleWishlist = { onToggleWishlist(movie) },
                    onClick = { onMovieClick(movie) }
                )
            }
        }

        when (append) {
            is LoadState.Loading -> item(key = "append_loading") {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            is LoadState.Error -> item(key = "append_error") {
                PagingError(error = append.error, onRetry = movies::retry)
            }

            else -> Unit
        }
    }
}

@Composable
private fun SeriesRow(item: Series) {
    val colors = MaterialTheme.colorScheme
    val uriHandler = LocalUriHandler.current
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.5f), shape)
            // для серіалів немає екрана деталей, тому відкриваємо сторінку на TMDB
            .clickable { uriHandler.openUri("https://www.themoviedb.org/tv/${item.id}") }
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PosterImage(
            url = item.posterUrl,
            modifier = Modifier.width(64.dp).height(96.dp).clip(RoundedCornerShape(12.dp))
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = item.title,
                color = colors.onBackground,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                RatingPill(item.rating)
                if (item.year.isNotBlank()) {
                    Text(
                        text = "  •  ${item.year}",
                        color = colors.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
            }
            if (item.overview.isNotBlank()) {
                Text(
                    text = item.overview,
                    color = colors.onSurfaceVariant,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}