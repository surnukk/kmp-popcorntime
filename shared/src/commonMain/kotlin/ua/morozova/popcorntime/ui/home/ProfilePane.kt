package ua.morozova.popcorntime.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import popcorntime.shared.generated.resources.*
import ua.morozova.popcorntime.domain.movies.Movie
import ua.morozova.popcorntime.domain.movies.MovieReview
import ua.morozova.popcorntime.domain.profile.User
import ua.morozova.popcorntime.ui.components.*

@Composable
fun ProfilePane(
    user: User?,
    reviews: List<MovieReview>,
    wishlist: List<Movie>,
    genresById: Map<Int, List<Int>>,
    selectedId: Int?,
    onMovieClick: (Movie) -> Unit,
    onToggleWishlist: (Movie) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    bottomPadding: Dp = 24.dp
) {
    val colors = MaterialTheme.colorScheme
    var showWatched by rememberSaveable { mutableStateOf(true) }
    var chip by rememberSaveable { mutableIntStateOf(0) }
    val filter = ProfileFilter.entries[chip]

    // фільтрація працює на реальних даних: жанри з БД, оцінка, рейтинг TMDB
    val shownReviews = reviews.filter {
        filter.accepts(genresById[it.movie.id].orEmpty(), isTop = (it.score ?: 0) >= 8)
    }
    val shownWishlist = wishlist.filter {
        filter.accepts(it.genreIds, isTop = it.rating >= 7.5)
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIcon(Res.drawable.ic_movie, size = 26.dp, tint = colors.primary)
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(Res.string.app_name),
                color = colors.primary,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "card") {
                ProfileCard(
                    user = user,
                    stats = listOf(
                        reviews.size.toString() to stringResource(Res.string.stat_watched),
                        wishlist.size.toString() to stringResource(Res.string.stat_wishlist),
                        (reviews.avgScore()?.oneDecimal() ?: "–") to stringResource(Res.string.stat_rating),
                        "—" to stringResource(Res.string.stat_runtime)
                    ),
                    onLogout = onLogout
                )
            }

            item(key = "tabs") {
                val shape = RoundedCornerShape(18.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(colors.surfaceContainerLow)
                        .border(1.dp, colors.outlineVariant.copy(alpha = 0.4f), shape)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TabSegment(
                        text = stringResource(Res.string.profile_tab_wishlist, wishlist.size),
                        selected = !showWatched,
                        onClick = { showWatched = false },
                        modifier = Modifier.weight(1f)
                    )
                    TabSegment(
                        text = stringResource(Res.string.profile_tab_watched, reviews.size),
                        selected = showWatched,
                        onClick = { showWatched = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item(key = "chips") {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileFilter.entries.forEachIndexed { index, option ->
                        ProfileChip(
                            text = stringResource(option.label),
                            selected = index == chip,
                            onClick = { chip = index }
                        )
                    }
                }
            }

            if (showWatched) {
                when {
                    reviews.isEmpty() -> item(key = "empty_watched") {
                        EmptyHint(stringResource(Res.string.profile_empty_watched))
                    }

                    shownReviews.isEmpty() -> item(key = "empty_filter_watched") {
                        EmptyHint(stringResource(Res.string.profile_empty_filter))
                    }

                    else -> items(items = shownReviews, key = { "r${it.movie.id}" }) { review ->
                        ReviewCard(
                            review = review,
                            selected = review.movie.id == selectedId,
                            onClick = { onMovieClick(review.movie) }
                        )
                    }
                }
            } else {
                when {
                    wishlist.isEmpty() -> item(key = "empty_wishlist") {
                        EmptyHint(stringResource(Res.string.profile_empty_wishlist))
                    }

                    shownWishlist.isEmpty() -> item(key = "empty_filter_wishlist") {
                        EmptyHint(stringResource(Res.string.profile_empty_filter))
                    }

                    else -> items(items = shownWishlist, key = { "w${it.id}" }) { movie ->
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
}

@Composable
private fun ProfileCard(
    user: User?,
    stats: List<Pair<String, String>>,
    onLogout: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    val initials = listOfNotNull(user?.firstName, user?.lastName)
        .mapNotNull { it.firstOrNull() }
        .joinToString("")
        .uppercase()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.4f), shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.surfaceContainerHigh)
                    .border(2.dp, colors.primary.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = colors.primary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = user?.let { "${it.firstName} ${it.lastName}" }.orEmpty(),
                    color = colors.onBackground,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = user?.let { "@${it.username}" }.orEmpty(),
                    color = colors.onSurfaceVariant,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.primary.copy(alpha = 0.12f))
                        .border(1.dp, colors.primary.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIcon(Res.drawable.ic_star, size = 11.dp, tint = colors.primary)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(Res.string.profile_badge),
                        color = colors.primary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            // замість іконки «редагувати профіль» — кнопка «Вийти»
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceContainerHigh)
                    .border(1.dp, colors.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .clickable(onClick = onLogout)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIcon(Res.drawable.ic_logout, size = 16.dp, tint = colors.secondary)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(Res.string.btn_logout),
                    color = colors.onSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            stats.forEachIndexed { index, (value, label) ->
                StatTile(
                    value = value,
                    label = label,
                    highlighted = index == 2,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
internal fun StatTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(colors.surfaceContainerLowest)
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.4f), shape)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = if (highlighted) colors.primary else colors.onBackground,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Text(
            text = label,
            color = colors.onSurfaceVariant,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TabSegment(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) colors.primary else colors.surfaceContainerLow)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}

@Composable
private fun ProfileChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(50)
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (selected) colors.onPrimary else colors.onSurface,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) colors.primary else colors.surfaceContainerLow)
            .border(
                1.dp,
                if (selected) colors.primary else colors.outlineVariant.copy(alpha = 0.6f),
                shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun EmptyHint(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 14.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp)
    )
}

// ---------- фільтри профілю ----------

private const val ANIMATION_GENRE = 16

/**
 * Усе — без фільтра; Фільми — усе, що не анімація; Мультфільми й аніме — жанр Animation;
 * Найкращі — оцінка 8+ (переглянуті) або рейтинг TMDB 7.5+ (список «хочу подивитись»).
 */
private enum class ProfileFilter(val label: StringResource) {
    ALL(Res.string.chip_all),
    MOVIES(Res.string.chip_movies),
    CARTOONS(Res.string.chip_cartoons),
    TOP(Res.string.chip_top);

    fun accepts(genres: List<Int>, isTop: Boolean): Boolean = when (this) {
        ALL -> true
        MOVIES -> ANIMATION_GENRE !in genres
        CARTOONS -> ANIMATION_GENRE in genres
        TOP -> isTop
    }
}

// ---------- спільне для Profile і Tracking ----------

internal fun List<MovieReview>.avgScore(): Double? =
    mapNotNull { it.score }.takeIf { it.isNotEmpty() }?.average()

/** Емодзі + підпис за оцінкою (заглушка замість збережених реакцій). */
internal fun scoreTag(score: Int?): Pair<String, String>? = when {
    score == null || score == 0 -> null
    score >= 9 -> "🤩" to "Masterpiece"
    score >= 7 -> "🔥" to "Great"
    score >= 5 -> "👍" to "Worth a watch"
    else -> "😐" to "Meh"
}

@Composable
internal fun ReviewCard(
    review: MovieReview,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(22.dp)
    val movie = review.movie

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
            modifier = Modifier.width(92.dp).height(138.dp).clip(RoundedCornerShape(16.dp))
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
                Spacer(Modifier.width(8.dp))
                ScoreBadge(review.score)
            }
            if (movie.year.isNotBlank()) {
                Text(movie.year, color = colors.onSurfaceVariant, fontSize = 13.sp)
            }
            scoreTag(review.score)?.let { (emoji, label) ->
                Text(
                    text = "$emoji $label",
                    color = colors.onSurface,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.surfaceContainerHigh)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            if (review.text.isNotBlank()) {
                Text(
                    text = "“${review.text}”",
                    color = colors.onSurfaceVariant,
                    fontSize = 13.sp,
                    fontStyle = FontStyle.Italic,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceContainerLowest)
                        .padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun ScoreBadge(score: Int?) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(10.dp)
    Text(
        text = "${score ?: "–"}/10 🍿",
        color = colors.primary,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(shape)
            .background(colors.primary.copy(alpha = 0.15f))
            .border(1.dp, colors.primary.copy(alpha = 0.5f), shape)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}