package ua.morozova.popcorntime.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import popcorntime.shared.generated.resources.*
import ua.morozova.popcorntime.domain.movies.AudienceReview
import ua.morozova.popcorntime.domain.movies.CastMember
import ua.morozova.popcorntime.domain.movies.Movie
import ua.morozova.popcorntime.domain.movies.MovieDetails
import ua.morozova.popcorntime.domain.movies.MovieReview
import ua.morozova.popcorntime.ui.components.*
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MovieDetailPane(
    movie: Movie?,
    inWishlist: Boolean,
    onToggleWishlist: () -> Unit,
    review: MovieReview?,
    onSaveReview: (score: Int?, text: String) -> Unit,
    onRemoveReview: () -> Unit,
    details: MovieDetails?,
    onSimilarClick: (Movie) -> Unit,
    showBack: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    if (movie == null) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AppIcon(Res.drawable.ic_movie, size = 56.dp, tint = colors.primary)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(Res.string.home_select_movie),
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    // локальний стан
    val watched = review != null
    val score = review?.score ?: 0
    var reactions by remember(movie.id) { mutableStateOf(setOf<Int>()) }
    var note by remember(movie.id, watched) { mutableStateOf(review?.text.orEmpty()) }
    var expanded by remember(movie.id) { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current
    val scrollState = rememberScrollState()
    // при переході на «схожий» фільм прокручуємо нагору
    LaunchedEffect(movie.id) { scrollState.scrollTo(0) }
    val cast = details?.cast.orEmpty()
    var showCast by remember(movie.id) { mutableStateOf(false) }
    var reviewFilter by remember(movie.id) { mutableStateOf(ReviewFilter.ALL) }
    var filterMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        // ---------- hero ----------
        Box(Modifier.fillMaxWidth().height(320.dp)) {
            PosterImage(movie.posterUrl, Modifier.matchParentSize())
            Box(
                Modifier.matchParentSize().background(
                    Brush.verticalGradient(0.4f to Color.Transparent, 1f to colors.background)
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (showBack) {
                    CircleIconButton(Res.drawable.ic_arrow_back, onClick = onBack)
                } else {
                    Spacer(Modifier.size(40.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircleIconButton(Res.drawable.ic_share, onClick = {})
                    BookmarkButton(inWishlist = inWishlist, onClick = onToggleWishlist)
                }
            }
            Column(
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp),
                horizontalAlignment = Alignment.End
            ) {
                val badgeShape = RoundedCornerShape(12.dp)
                Row(
                    modifier = Modifier
                        .clip(badgeShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .border(1.dp, colors.primary.copy(alpha = 0.6f), badgeShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIcon(Res.drawable.ic_fire, size = 16.dp, tint = colors.primary)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = movie.rating.oneDecimal(),
                        color = colors.primary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(Res.string.detail_ratings, HomeStubs.ratingsCount),
                    color = colors.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }
        }

        // ---------- вміст ----------
        Column(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = movie.genreIds.mapNotNull(::genreName)
                        .joinToString(" • ").uppercase()
                        .ifBlank { HomeStubs.genres },
                    color = colors.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append(movie.title) }
                        if (movie.year.isNotBlank()) {
                            withStyle(SpanStyle(color = colors.onSurfaceVariant, fontWeight = FontWeight.Normal)) {
                                append(" (${movie.year})")
                            }
                        }
                    },
                    color = colors.onBackground,
                    fontSize = 28.sp,
                    lineHeight = 34.sp
                )
            }

            // чипи: вікова категорія, тривалість, рік
            val certification = details?.certification
            val runtime = details?.runtimeMinutes
            if (certification != null || runtime != null || movie.year.isNotBlank()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    certification?.let { InfoChip(it) }
                    runtime?.let { InfoChip(formatRuntime(it), Res.drawable.ic_schedule) }
                    if (movie.year.isNotBlank()) InfoChip(movie.year)
                }
            }

            // платформи + трейлер
            val providers = details?.providers.orEmpty()
            val trailerUrl = details?.trailerUrl
            if (providers.isNotEmpty() || trailerUrl != null) {
                DetailCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = trailerUrl != null) {
                                trailerUrl?.let { uriHandler.openUri(it) }
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIcon(Res.drawable.ic_tv, size = 22.dp, tint = colors.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = if (providers.isNotEmpty())
                                    stringResource(Res.string.detail_available_n, providers.size)
                                else stringResource(Res.string.detail_trailer_title),
                                color = colors.onBackground, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (providers.isNotEmpty()) providers.joinToString(", ")
                                else stringResource(Res.string.detail_trailer_sub),
                                color = colors.onSurfaceVariant, fontSize = 12.sp,
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (trailerUrl != null) {
                            Text(
                                stringResource(Res.string.detail_trailer),
                                color = colors.primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
                            )
                            AppIcon(Res.drawable.ic_chevron_right, size = 18.dp, tint = colors.primary)
                        }
                    }
                }
            }

            // Wishlist / Watched
            val segShape = RoundedCornerShape(16.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(segShape)
                    .background(colors.surfaceContainerLow)
                    .border(1.dp, colors.outlineVariant.copy(alpha = 0.4f), segShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Segment(
                    text = stringResource(Res.string.detail_wishlist),
                    icon = if (inWishlist) Res.drawable.ic_bookmark else Res.drawable.ic_bookmark_border,
                    selected = inWishlist && !watched,
                    onClick = {
                        if (watched) onRemoveReview() else onToggleWishlist()
                    },
                    modifier = Modifier.weight(1f)
                )
                Segment(
                    text = stringResource(Res.string.detail_watched),
                    icon = Res.drawable.ic_check_circle,
                    selected = watched,
                    onClick = { if (!watched) onSaveReview(null, "") },
                    modifier = Modifier.weight(1f)
                )
            }

            if (watched) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIcon(Res.drawable.ic_schedule, size = 14.dp, tint = colors.primary)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = buildAnnotatedString {
                            append(stringResource(Res.string.detail_logged) + " ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = colors.onBackground)) {
                                append(HomeStubs.loggedDate)
                            }
                        },
                        color = colors.onSurfaceVariant,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        stringResource(Res.string.detail_edit_date),
                        color = colors.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold
                    )
                }

                // ---------- Your Rating & Reaction ----------
                DetailCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppIcon(Res.drawable.ic_edit, size = 20.dp, tint = colors.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(Res.string.detail_rating_title),
                            color = colors.onBackground,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = stringResource(Res.string.detail_saved),
                            color = colors.onSurfaceVariant,
                            fontSize = 10.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(colors.surfaceContainerHigh)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.height(16.dp))

                    val scoreShape = RoundedCornerShape(20.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(scoreShape)
                            .background(colors.surfaceContainerLowest)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                stringResource(Res.string.detail_score),
                                color = colors.onSurfaceVariant,
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = score.toString(),
                                color = colors.primary,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(" / 10", color = colors.onSurfaceVariant, fontSize = 14.sp)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(10) { i ->
                                val filled = i < score
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (filled) colors.primary else colors.surfaceContainerHigh)
                                        .clickable { onSaveReview(i + 1, note) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    AppIcon(
                                        icon = Res.drawable.ic_star,
                                        size = 14.dp,
                                        tint = if (filled) colors.onPrimary
                                        else colors.onSurfaceVariant.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "\"${scoreLabel(score)}\"",
                            color = colors.onSurface,
                            fontSize = 13.sp,
                            fontStyle = FontStyle.Italic,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(
                        stringResource(Res.string.detail_reaction_q),
                        color = colors.onSurfaceVariant, fontSize = 13.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HomeStubs.reactions.forEachIndexed { index, (emoji, label) ->
                            ReactionChip(
                                emoji = emoji,
                                label = label,
                                selected = index in reactions,
                                onClick = {
                                    reactions = if (index in reactions) reactions - index else reactions + index
                                }
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(
                        stringResource(Res.string.detail_notes),
                        color = colors.onSurfaceVariant, fontSize = 13.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    val noteShape = RoundedCornerShape(16.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(noteShape)
                            .background(colors.surfaceContainerLowest)
                            .border(1.dp, colors.outlineVariant.copy(alpha = 0.4f), noteShape)
                            .padding(12.dp)
                    ) {
                        BasicTextField(
                            value = note,
                            onValueChange = { note = it },
                            textStyle = TextStyle(color = colors.onSurface, fontSize = 14.sp),
                            cursorBrush = SolidColor(colors.primary),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            decorationBox = { inner ->
                                Box {
                                    if (note.isEmpty()) {
                                        Text(
                                            stringResource(Res.string.detail_notes_hint),
                                            color = colors.onSurfaceVariant.copy(alpha = 0.6f),
                                            fontSize = 14.sp
                                        )
                                    }
                                    inner()
                                }
                            }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                stringResource(Res.string.detail_private),
                                color = colors.onSurfaceVariant, fontSize = 11.sp
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.primary)
                                    .clickable { onSaveReview(score.takeIf { it > 0 }, note) },
                                contentAlignment = Alignment.Center
                            ) {
                                AppIcon(Res.drawable.ic_send, size = 16.dp, tint = colors.onPrimary)
                            }
                        }
                    }
                }
            }

            // ---------- Synopsis ----------
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(Res.string.detail_synopsis),
                    color = colors.onBackground,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = movie.overview.ifBlank { stringResource(Res.string.detail_no_overview) },
                    color = colors.onSurfaceVariant,
                    fontSize = 15.sp,
                    lineHeight = 23.sp,
                    maxLines = if (expanded) Int.MAX_VALUE else 5,
                    overflow = TextOverflow.Ellipsis
                )
                if (movie.overview.length > 160) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { expanded = !expanded }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (expanded) stringResource(Res.string.detail_read_less)
                            else stringResource(Res.string.detail_read_more),
                            color = colors.primary, fontSize = 13.sp, fontWeight = FontWeight.Bold
                        )
                        AppIcon(
                            icon = Res.drawable.ic_expand_more,
                            modifier = Modifier.rotate(if (expanded) 180f else 0f),
                            size = 18.dp,
                            tint = colors.primary
                        )
                    }
                }
            }

            // ---------- Твій відгук (цитата) ----------
            val savedText = review?.text?.trim().orEmpty()
            if (savedText.isNotEmpty()) {
                MyReviewQuote(text = savedText, score = review?.score)
            }

            // ---------- Cast & Crew ----------
            if (cast.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(Res.string.detail_cast),
                        color = colors.onBackground,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        stringResource(Res.string.detail_view_all_n, cast.size),
                        color = colors.primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showCast = true }
                            .padding(4.dp)
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(cast.take(12)) { member -> CastItem(member) }
                }
            }

            // ---------- Audience Reactions ----------
            if (details != null) {
                val allReviews = details.reviews
                val shownReviews = allReviews.filter { reviewFilter.matches(it) }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(Res.string.detail_audience),
                        color = colors.onBackground,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        allReviews.size.toString(),
                        color = colors.onSurfaceVariant,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colors.surfaceContainerHigh)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                    Spacer(Modifier.weight(1f))
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { filterMenu = true }
                                .padding(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                stringResource(Res.string.detail_filter),
                                color = colors.primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.width(4.dp))
                            AppIcon(Res.drawable.ic_tune, size = 16.dp, tint = colors.primary)
                        }
                        DropdownMenu(
                            expanded = filterMenu,
                            onDismissRequest = { filterMenu = false }
                        ) {
                            ReviewFilter.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            option.label(),
                                            color = if (option == reviewFilter) colors.primary else colors.onSurface
                                        )
                                    },
                                    onClick = {
                                        reviewFilter = option
                                        filterMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                if (shownReviews.isEmpty()) {
                    Text(
                        stringResource(Res.string.detail_no_reviews),
                        color = colors.onSurfaceVariant, fontSize = 14.sp
                    )
                } else {
                    shownReviews.forEach { item -> ReviewCard(item) }
                }
            }

            // ---------- Схожі фільми ----------
            val similar = details?.similar.orEmpty()
            if (similar.isNotEmpty()) {
                Text(
                    stringResource(Res.string.detail_similar),
                    color = colors.onBackground,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(similar, key = { it.id }) { item ->
                        SimilarCard(item, onClick = { onSimilarClick(item) })
                    }
                }
            }
        }
    }

    // шторка з повним складом — поза скрол-колонкою
    if (showCast) {
        CastSheet(cast = cast, onDismiss = { showCast = false })
    }
}

// ---------- допоміжні шматочки деталей ----------

private fun scoreLabel(score: Int): String = when {
    score >= 9 -> "Masterpiece of Modern Cinema"
    score >= 7 -> "Really good evening"
    score >= 5 -> "Worth a watch"
    score >= 1 -> "Not my kind of night"
    else -> "Tap a star to rate"
}

private fun formatRuntime(minutes: Int): String = "${minutes / 60}h ${minutes % 60}m"

private enum class ReviewFilter {
    ALL, POSITIVE, CRITICAL;

    fun matches(review: AudienceReview): Boolean = when (this) {
        ALL -> true
        POSITIVE -> (review.score ?: 0.0) >= 7.0
        CRITICAL -> review.score != null && review.score < 7.0
    }
}

@Composable
private fun ReviewFilter.label(): String = stringResource(
    when (this) {
        ReviewFilter.ALL -> Res.string.detail_filter_all
        ReviewFilter.POSITIVE -> Res.string.detail_filter_positive
        ReviewFilter.CRITICAL -> Res.string.detail_filter_critical
    }
)

@Composable
private fun DetailCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.4f), shape)
            .padding(16.dp),
        content = content
    )
}

@Composable
private fun InfoChip(text: String, icon: DrawableResource? = null) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.5f), shape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            AppIcon(icon, size = 12.dp, tint = colors.onSurfaceVariant)
            Spacer(Modifier.width(4.dp))
        }
        Text(text, color = colors.onSurface, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Segment(
    text: String,
    icon: DrawableResource,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val content = if (selected) colors.onPrimary else colors.onSurfaceVariant
    Row(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) colors.primary else Color.Transparent)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        AppIcon(icon, size = 18.dp, tint = content)
        Spacer(Modifier.width(8.dp))
        Text(text, color = content, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ReactionChip(emoji: String, label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) colors.primary.copy(alpha = 0.12f) else colors.surfaceContainerHigh.copy(alpha = 0.5f))
            .border(1.dp, if (selected) colors.primary else colors.outlineVariant.copy(alpha = 0.5f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji, fontSize = 14.sp)
        Spacer(Modifier.width(6.dp))
        Text(
            label,
            color = if (selected) colors.primary else colors.onSurface,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun CastItem(member: CastMember) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.width(76.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        PosterImage(
            url = member.photoUrl,
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .border(
                    width = if (member.isDirector) 2.dp else 1.dp,
                    color = if (member.isDirector) colors.primary else colors.outlineVariant.copy(alpha = 0.5f),
                    shape = CircleShape
                )
        )
        Text(
            member.name, color = colors.onBackground, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center
        )
        Text(
            text = if (member.isDirector) stringResource(Res.string.detail_director) else member.role,
            color = colors.onSurfaceVariant, fontSize = 11.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CastSheet(cast: List<CastMember>, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surfaceContainerLow
    ) {
        Text(
            text = stringResource(Res.string.detail_cast),
            color = colors.onBackground,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(cast) { member ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PosterImage(
                        url = member.photoUrl,
                        modifier = Modifier.size(48.dp).clip(CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            member.name, color = colors.onBackground,
                            fontSize = 15.sp, fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (member.isDirector) stringResource(Res.string.detail_director) else member.role,
                            color = colors.onSurfaceVariant, fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SimilarCard(movie: Movie, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .width(120.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        PosterImage(
            url = movie.posterUrl,
            modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(16.dp))
        )
        Text(
            movie.title, color = colors.onBackground, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 2, overflow = TextOverflow.Ellipsis
        )
        RatingPill(movie.rating)
    }
}

@Composable
private fun ReviewCard(review: AudienceReview) {
    val colors = MaterialTheme.colorScheme
    var expanded by remember { mutableStateOf(false) }
    DetailCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape).background(colors.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    review.author.firstOrNull()?.uppercase() ?: "?",
                    color = colors.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    review.author, color = colors.onBackground, fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(review.date, color = colors.onSurfaceVariant, fontSize = 11.sp)
            }
            review.score?.let { score ->
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.primary.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIcon(Res.drawable.ic_star, size = 12.dp, tint = colors.primary)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${score.roundToInt()}/10",
                        color = colors.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        // тап по тексту розгортає / згортає довгий відгук
        Text(
            text = review.text,
            color = colors.onSurfaceVariant,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            maxLines = if (expanded) Int.MAX_VALUE else 6,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.clickable { expanded = !expanded }
        )
    }
}

@Composable
private fun MyReviewQuote(text: String, score: Int?) {
    val colors = MaterialTheme.colorScheme
    DetailCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIcon(Res.drawable.ic_edit, size = 18.dp, tint = colors.primary)
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(Res.string.detail_my_review),
                color = colors.onBackground,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            if (score != null && score > 0) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.primary.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIcon(Res.drawable.ic_star, size = 12.dp, tint = colors.primary)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "$score/10",
                        color = colors.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // цитата: вертикальна смужка + курсивний текст у лапках
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(
                Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(colors.primary)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = "\u201C$text\u201D",
                color = colors.onSurface,
                fontSize = 15.sp,
                lineHeight = 23.sp,
                fontStyle = FontStyle.Italic
            )
        }
    }
}