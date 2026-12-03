package ua.morozova.popcorntime.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import ua.morozova.popcorntime.domain.movies.MovieReview
import ua.morozova.popcorntime.ui.components.*

@Composable
fun TrackingPane(
    reviews: List<MovieReview>,
    selectedId: Int?,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
    bottomPadding: Dp = 24.dp
) {
    val colors = MaterialTheme.colorScheme

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIcon(Res.drawable.ic_schedule, size = 26.dp, tint = colors.primary)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(Res.string.tracking_title),
                    color = colors.primary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Text(
                text = stringResource(Res.string.tracking_subtitle),
                color = colors.onSurfaceVariant,
                fontSize = 13.sp
            )
        }

        if (reviews.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AppIcon(Res.drawable.ic_check_circle, size = 56.dp, tint = colors.primary)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(Res.string.tracking_empty),
                    color = colors.onBackground,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(Res.string.tracking_empty_hint),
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
                item(key = "stats") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile(
                            value = reviews.size.toString(),
                            label = stringResource(Res.string.stat_watched),
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            value = reviews.avgScore()?.oneDecimal() ?: "–",
                            label = stringResource(Res.string.stat_rating),
                            highlighted = true,
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            value = reviews.mapNotNull { it.score }.maxOrNull()?.toString() ?: "–",
                            label = stringResource(Res.string.stat_best),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                items(items = reviews, key = { it.movie.id }) { review ->
                    DiaryRow(
                        review = review,
                        selected = review.movie.id == selectedId,
                        onClick = { onMovieClick(review.movie) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DiaryRow(review: MovieReview, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    val movie = review.movie
    val tag = scoreTag(review.score)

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
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PosterImage(
            url = movie.posterUrl,
            modifier = Modifier.width(56.dp).height(80.dp).clip(RoundedCornerShape(12.dp))
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = movie.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIcon(Res.drawable.ic_star, size = 12.dp, tint = colors.primary)
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "${review.score ?: "–"}/10" +
                            (tag?.let { "  •  ${it.first} ${it.second}" } ?: ""),
                    color = colors.onSurfaceVariant,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ThinProgress(progress = (review.score ?: 0) / 10f)
        }
    }
}