package ua.morozova.popcorntime.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import ua.morozova.popcorntime.ui.components.*
import kotlin.math.roundToInt

private const val TRENDING_START = 1
private const val TRENDING_COUNT = 8

@Composable
fun MovieListPane(
    userName: String?,
    movies: LazyPagingItems<Movie>,
    selectedId: Int?,
    wishlist: Set<Int>,
    onMovieClick: (Movie) -> Unit,
    onToggleWishlist: (Int) -> Unit,
    modifier: Modifier = Modifier,
    bottomPadding: Dp = 24.dp
) {
    val refresh = movies.loadState.refresh

    Column(modifier = modifier.fillMaxSize()) {
        HomeTopBar(onRefresh = movies::refresh)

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

            else -> MovieList(
                userName = userName,
                movies = movies,
                selectedId = selectedId,
                wishlist = wishlist,
                onMovieClick = onMovieClick,
                onToggleWishlist = onToggleWishlist,
                bottomPadding = bottomPadding
            )
        }
    }
}

@Composable
private fun MovieList(
    userName: String?,
    movies: LazyPagingItems<Movie>,
    selectedId: Int?,
    wishlist: Set<Int>,
    onMovieClick: (Movie) -> Unit,
    onToggleWishlist: (Int) -> Unit,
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
                        onToggleWishlist = { onToggleWishlist(movie.id) },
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
                                    onToggleWishlist = { onToggleWishlist(movie.id) },
                                    onClick = { onMovieClick(movie) }
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "cartoons") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    icon = Res.drawable.ic_movie,
                    title = stringResource(Res.string.home_cartoons),
                    action = stringResource(Res.string.home_explore)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HomeStubs.cartoons.forEach { CozyCard(it, Modifier.weight(1f)) }
                }
            }
        }

        item(key = "series") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    icon = Res.drawable.ic_tv,
                    title = stringResource(Res.string.home_series),
                    action = stringResource(Res.string.home_in_progress, HomeStubs.series.size),
                    actionAsPill = true
                )
                HomeStubs.series.forEach { SeriesRow(it) }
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
                    onToggleWishlist = { onToggleWishlist(movie.id) },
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
private fun CozyCard(item: StubCartoon, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.5f), shape)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        listOf(colors.surfaceContainerHigh, colors.primary.copy(alpha = 0.25f))
                    )
                )
        ) {
            AppIcon(
                icon = Res.drawable.ic_movie,
                modifier = Modifier.align(Alignment.Center),
                size = 32.dp,
                tint = colors.onSurface.copy(alpha = 0.35f)
            )
            Text(
                text = item.duration,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Column(Modifier.padding(horizontal = 4.dp, vertical = 2.dp)) {
            Text(
                text = item.title,
                color = colors.onBackground,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.genres,
                color = colors.onSurfaceVariant,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SeriesRow(item: StubSeries) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.5f), shape)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PosterImage(
            url = null,
            modifier = Modifier.width(64.dp).height(84.dp).clip(RoundedCornerShape(12.dp))
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.title,
                    color = colors.onBackground,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = item.episode,
                    color = colors.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = item.next,
                color = colors.onSurfaceVariant,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            ThinProgress(item.progress)
            Row {
                Text(
                    text = item.remaining,
                    color = colors.onSurfaceVariant,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${(item.progress * 100).roundToInt()}%",
                    color = colors.onSurfaceVariant,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}