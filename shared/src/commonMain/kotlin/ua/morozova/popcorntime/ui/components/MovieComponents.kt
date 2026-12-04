package ua.morozova.popcorntime.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import popcorntime.shared.generated.resources.*
import ua.morozova.popcorntime.domain.auth.AuthException
import ua.morozova.popcorntime.domain.auth.toStringResource
import ua.morozova.popcorntime.domain.movies.Movie
import kotlin.math.roundToInt


@Composable
fun AppIcon(
    icon: DrawableResource,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    Icon(
        painter = painterResource(icon),
        contentDescription = null,
        tint = tint,
        modifier = modifier.size(size)
    )
}

@Composable
fun PosterImage(url: String?, modifier: Modifier = Modifier) {
    val placeholder = MaterialTheme.colorScheme.surfaceContainerHigh
    if (url == null) {
        Box(modifier = modifier.background(placeholder), contentAlignment = Alignment.Center) {
            AppIcon(
                icon = Res.drawable.ic_movie,
                size = 32.dp,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    } else {
        AsyncImage(
            model = url,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.background(placeholder)
        )
    }
}

internal fun Double.oneDecimal(): String {
    val r = (this * 10).roundToInt()
    return "${r / 10}.${r % 10}"
}

internal fun Movie.matchPercent(): Int = (rating * 10).roundToInt().coerceIn(0, 100)

@Composable
fun CircleIconButton(
    icon: DrawableResource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    size: Dp = 40.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        AppIcon(icon = icon, size = size * 0.5f, tint = tint)
    }
}

@Composable
fun BookmarkButton(
    inWishlist: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    CircleIconButton(
        icon = if (inWishlist) Res.drawable.ic_bookmark else Res.drawable.ic_bookmark_border,
        onClick = onClick,
        modifier = modifier,
        tint = if (inWishlist) MaterialTheme.colorScheme.primary else Color.White,
        size = size
    )
}

@Composable
fun RatingPill(rating: Double, modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(8.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(primary.copy(alpha = 0.18f))
            .border(1.dp, primary.copy(alpha = 0.5f), shape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIcon(Res.drawable.ic_star, size = 12.dp, tint = primary)
        Spacer(Modifier.width(4.dp))
        Text(
            text = rating.oneDecimal(),
            color = primary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ThinProgress(progress: Float, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(colors.surfaceContainerHigh)
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .clip(CircleShape)
                .background(colors.primary)
        )
    }
}

@Composable
fun ActionButton(
    text: String,
    icon: DrawableResource,
    filled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    val content = if (filled) colors.onPrimary else colors.onSurface
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(if (filled) colors.primary else colors.surfaceContainerHigh.copy(alpha = 0.9f))
            .then(
                if (filled) Modifier
                else Modifier.border(1.dp, colors.outlineVariant.copy(alpha = 0.6f), shape)
            )
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        AppIcon(icon, size = 18.dp, tint = if (filled) content else colors.secondary)
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            color = content,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SectionHeader(
    icon: DrawableResource,
    title: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    actionAsPill: Boolean = false,
    onActionClick: (() -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        AppIcon(icon, size = 20.dp, tint = colors.primary)
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onBackground,
            modifier = Modifier.weight(1f)
        )
        if (action != null) {
            if (actionAsPill) {
                Text(
                    text = action,
                    color = colors.onSurfaceVariant,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.surfaceContainerHigh)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            } else {
                Text(
                    text = action,
                    color = colors.primary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = onActionClick != null) { onActionClick?.invoke() }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }
    }
}

// ---------- верхня панель і привітання ----------

@Composable
fun HomeTopBar(onRefresh: () -> Unit, modifier: Modifier = Modifier,  onSearchClick: () -> Unit = {}) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIcon(Res.drawable.ic_movie, size = 26.dp, tint = colors.primary)
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(Res.string.app_name),
            color = colors.primary,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.weight(1f)
        )
        TopBarAction(Res.drawable.ic_refresh, onRefresh)
        TopBarAction(Res.drawable.ic_search, onClick = onSearchClick)
        Box {
            TopBarAction(Res.drawable.ic_notifications, onClick = {})
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 8.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colors.secondaryContainer)
            )
        }
    }
}

@Composable
private fun TopBarAction(icon: DrawableResource, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        AppIcon(icon, size = 22.dp)
    }
}

@Composable
fun HomeHeader(userName: String?) {
    var selected by remember { mutableStateOf(0) }
    val chips = listOf(
        Res.string.chip_all,
        Res.string.chip_movies,
        Res.string.chip_tv,
        Res.string.chip_cartoons
    )
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = userName?.let { stringResource(Res.string.home_greeting, it) }
                ?: stringResource(Res.string.home_greeting_guest),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = stringResource(Res.string.home_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            chips.forEachIndexed { index, res ->
                FilterChipItem(
                    text = stringResource(res),
                    selected = index == selected,
                    onClick = { selected = index }
                )
            }
        }
    }
}

@Composable
private fun FilterChipItem(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(50)
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        color = if (selected) colors.primary else colors.onSurface,
        modifier = Modifier
            .clip(shape)
            .background(colors.surfaceContainerLow)
            .border(1.dp, if (selected) colors.primary else colors.outlineVariant.copy(alpha = 0.6f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

// ---------- Tonight's Spotlight ----------

@Composable
fun SpotlightCard(
    movie: Movie,
    inWishlist: Boolean,
    onToggleWishlist: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(420.dp)
            .clip(shape)
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.5f), shape)
            .clickable(onClick = onClick)
    ) {
        PosterImage(movie.posterUrl, Modifier.matchParentSize())
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(
                    0.35f to Color.Transparent,
                    0.85f to colors.background.copy(alpha = 0.92f),
                    1f to colors.background
                )
            )
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.secondaryContainer)
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(colors.onSecondaryContainer))
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(Res.string.home_spotlight),
                color = colors.onSecondaryContainer,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }

        BookmarkButton(
            inWishlist = inWishlist,
            onClick = onToggleWishlist,
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
        )

        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RatingPill(movie.rating)
                if (movie.year.isNotBlank()) {
                    Text(
                        text = "  •  ${movie.year}",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }
            }
            Text(
                text = movie.title,
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = movie.overview.ifBlank { stringResource(Res.string.detail_no_overview) },
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionButton(
                    text = if (inWishlist) stringResource(Res.string.btn_in_wishlist)
                    else stringResource(Res.string.btn_wishlist),
                    icon = if (inWishlist) Res.drawable.ic_check_circle else Res.drawable.ic_add,
                    filled = true,
                    onClick = onToggleWishlist,
                    modifier = Modifier.weight(1f)
                )
                ActionButton(
                    text = stringResource(Res.string.btn_trailer),
                    icon = Res.drawable.ic_play,
                    filled = false,
                    onClick = onClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// ---------- картка для горизонтального «Trending» ----------

@Composable
fun TrendingCard(
    movie: Movie,
    selected: Boolean,
    inWishlist: Boolean,
    onToggleWishlist: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val posterShape = RoundedCornerShape(20.dp)
    val badgeShape = RoundedCornerShape(8.dp)

    Column(
        modifier = modifier.width(148.dp).clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(posterShape)
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) colors.primary else colors.outlineVariant.copy(alpha = 0.5f),
                    shape = posterShape
                )
        ) {
            PosterImage(movie.posterUrl, Modifier.matchParentSize())
            BookmarkButton(
                inWishlist = inWishlist,
                onClick = onToggleWishlist,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                size = 32.dp
            )
            Text(
                text = "${movie.matchPercent()}% " + stringResource(Res.string.home_match),
                color = colors.primary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .clip(badgeShape)
                    .background(Color.Black.copy(alpha = 0.6f))
                    .border(1.dp, colors.primary.copy(alpha = 0.5f), badgeShape)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Column {
            Text(
                text = movie.title,
                color = colors.onBackground,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (movie.year.isNotBlank()) {
                    Text(
                        text = "${movie.year}  •  ",
                        color = colors.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
                AppIcon(Res.drawable.ic_star, size = 11.dp, tint = colors.primary)
                Spacer(Modifier.width(3.dp))
                Text(
                    text = movie.rating.oneDecimal(),
                    color = colors.onSurfaceVariant,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ---------- картка списку (хвіст пагінованого списку) ----------

@Composable
fun MovieRow(
    movie: Movie,
    selected: Boolean,
    inWishlist: Boolean,
    onToggleWishlist: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    val match = movie.matchPercent()

    Row(
        modifier = modifier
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
            modifier = Modifier.weight(1f).height(108.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                    if (movie.year.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = movie.year,
                            color = colors.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = movie.overview.ifBlank { stringResource(Res.string.detail_no_overview) },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ThinProgress(progress = match / 100f)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$match% " + stringResource(Res.string.home_match),
                        color = colors.onSurfaceVariant,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onToggleWishlist)
                            .padding(4.dp)
                    ) {
                        AppIcon(
                            icon = if (inWishlist) Res.drawable.ic_bookmark else Res.drawable.ic_bookmark_border,
                            size = 20.dp,
                            tint = if (inWishlist) colors.primary else colors.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// ---------- навігація: знизу (телефон) і збоку (широкий екран) ----------

private class NavEntry(val icon: DrawableResource, val label: StringResource)

private val navEntries = listOf(
    NavEntry(Res.drawable.ic_fire, Res.string.nav_discover),
    NavEntry(Res.drawable.ic_schedule, Res.string.nav_tracking),
    NavEntry(Res.drawable.ic_bookmark_border, Res.string.nav_watchlist),
    NavEntry(Res.drawable.ic_person, Res.string.nav_profile)
)

const val NAV_DISCOVER = 0
const val NAV_TRACKING = 1
const val NAV_WATCHLIST = 2
const val NAV_PROFILE = 3

@Composable
fun BottomNavBar(
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    selectedIndex: Int = NAV_DISCOVER
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(32.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceContainerLow.copy(alpha = 0.97f))
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.5f), shape)
            .padding(vertical = 10.dp)
    ) {
        navEntries.forEachIndexed { index, entry ->
            NavItem(
                entry = entry,
                selected = index == selectedIndex,
                onClick = { onItemClick(index) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun SideNavRail(
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    selectedIndex: Int = NAV_DISCOVER
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .width(88.dp)
            .fillMaxHeight()
            .background(colors.surfaceContainerLowest)
            .padding(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        navEntries.forEachIndexed { index, entry ->
            NavItem(
                entry = entry,
                selected = index == selectedIndex,
                onClick = { onItemClick(index) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun NavItem(
    entry: NavEntry,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val tint = if (selected) colors.primary else colors.onSurfaceVariant.copy(alpha = 0.8f)
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        AppIcon(entry.icon, size = 24.dp, tint = tint)
        Text(
            text = stringResource(entry.label),
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = tint
        )
        Box(
            Modifier
                .size(4.dp)
                .clip(CircleShape)
                .background(if (selected) colors.primary else Color.Transparent)
        )
    }
}

// ---------- помилка з кнопкою Retry ----------

@Composable
fun PagingError(error: Throwable, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val message = stringResource(
        (error as? AuthException)?.error?.toStringResource() ?: Res.string.error_unknown
    )
    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))
        PrimaryButton(
            text = stringResource(Res.string.btn_retry),
            onClick = onRetry,
            modifier = Modifier.widthIn(max = 200.dp)
        )
    }
}