package ua.morozova.popcorntime.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import popcorntime.shared.generated.resources.*
import ua.morozova.popcorntime.domain.movies.Movie
import ua.morozova.popcorntime.ui.components.*
import androidx.compose.foundation.lazy.LazyRow

@Composable
fun SavedMoviesPane(
    movies: List<Movie>,
    selectedId: Int?,
    sort: SavedSort,
    onSortChange: (SavedSort) -> Unit,
    onMovieClick: (Movie) -> Unit,
    onToggleWishlist: (Movie) -> Unit,
    modifier: Modifier = Modifier,
    bottomPadding: Dp = 24.dp
) {
    val colors = MaterialTheme.colorScheme

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIcon(Res.drawable.ic_bookmark, size = 26.dp, tint = colors.primary)
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(Res.string.saved_title),
                color = colors.primary,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(Res.string.saved_count, movies.size),
                color = colors.onSurfaceVariant,
                fontSize = 13.sp
            )
        }

        if (movies.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = SavedSort.entries, key = { it.name }) { option ->
                    FilterPill(
                        text = option.label(),
                        selected = option == sort,
                        onClick = { onSortChange(option) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        if (movies.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AppIcon(Res.drawable.ic_bookmark_border, size = 56.dp, tint = colors.primary)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(Res.string.saved_empty),
                    color = colors.onBackground,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(Res.string.saved_empty_hint),
                    color = colors.onSurfaceVariant,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items = movies, key = { it.id }) { movie ->
                    SavedMovieRow(
                        movie = movie,
                        selected = movie.id == selectedId,
                        onClick = { onMovieClick(movie) },
                        onRemove = { onToggleWishlist(movie) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SavedMovieRow(
    movie: Movie,
    selected: Boolean,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceContainerLow)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) colors.primary else colors.outlineVariant.copy(alpha = 0.5f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PosterImage(
            url = movie.posterUrl,
            modifier = Modifier.width(76.dp).height(108.dp).clip(RoundedCornerShape(16.dp))
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onRemove)
                        .padding(4.dp)
                ) {
                    AppIcon(Res.drawable.ic_bookmark, size = 22.dp, tint = colors.primary)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                RatingPill(movie.rating)
                if (movie.year.isNotBlank()) {
                    Text(
                        text = "  •  ${movie.year}",
                        color = colors.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                movie.genreIds.mapNotNull(::genreName).take(3).forEach { name ->
                    Text(
                        text = name,
                        color = colors.onSurface,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colors.surfaceContainerHigh)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedSort.label(): String = stringResource(
    when (this) {
        SavedSort.NEWEST -> Res.string.sort_newest
        SavedSort.OLDEST -> Res.string.sort_oldest
        SavedSort.RATING -> Res.string.sort_rating
        SavedSort.TITLE -> Res.string.sort_title
    }
)