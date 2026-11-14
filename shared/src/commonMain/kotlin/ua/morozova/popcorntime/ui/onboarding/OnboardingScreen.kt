package ua.morozova.popcorntime.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import popcorntime.shared.generated.resources.*
import ua.morozova.popcorntime.ui.components.AppLogo
import ua.morozova.popcorntime.ui.components.CenteredScrollColumn
import ua.morozova.popcorntime.ui.components.isTwoPaneLayout
import ua.morozova.popcorntime.ui.onboarding.OnboardingContract.Effect
import ua.morozova.popcorntime.ui.onboarding.OnboardingContract.Intent
import ua.morozova.popcorntime.ui.onboarding.OnboardingContract.State
import androidx.compose.ui.draw.shadow
import ua.morozova.popcorntime.ui.components.BrandPanel
import ua.morozova.popcorntime.ui.components.FeatureChipsRow
import ua.morozova.popcorntime.ui.components.PaneDivider
import ua.morozova.popcorntime.ui.components.PanelDescription
import ua.morozova.popcorntime.ui.components.PanelHeading
import ua.morozova.popcorntime.ui.components.AuthChip

data class OnboardingPage(
    val titleRes: StringResource,
    val descRes: StringResource,
    val emoji: String
)

val onboardingPages = listOf(
    OnboardingPage(Res.string.onboarding_title_1, Res.string.onboarding_desc_1, "🔥"),
    OnboardingPage(Res.string.onboarding_title_2, Res.string.onboarding_desc_2, "⭐"),
    OnboardingPage(Res.string.onboarding_title_3, Res.string.onboarding_desc_3, "🎬")
)

@Composable
fun OnboardingScreen(
    onNavigateToAuth: () -> Unit,
    viewModel: OnboardingViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnNavigateToAuth by rememberUpdatedState(onNavigateToAuth)

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                Effect.NavigateToAuth -> currentOnNavigateToAuth()
            }
        }
    }

    OnboardingContent(
        state = state,
        onIntent = viewModel::onIntent
    )
}

@Composable
private fun OnboardingContent(
    state: State,
    onIntent: (Intent) -> Unit
) {
    val pagerState = rememberPagerState(
        initialPage = state.currentPage,
        pageCount = { state.pageCount }
    )

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            onIntent(Intent.PageChanged(page))
        }
    }
    LaunchedEffect(state.currentPage) {
        if (pagerState.currentPage != state.currentPage) {
            pagerState.animateScrollToPage(state.currentPage)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (isTwoPaneLayout()) {
            OnboardingTwoPane(state, pagerState, onIntent)
        } else {
            OnboardingSinglePane(state, pagerState, onIntent)
        }
    }
}

@Composable
private fun OnboardingSinglePane(
    state: State,
    pagerState: PagerState,
    onIntent: (Intent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            SkipButton(
                onClick = { onIntent(Intent.SkipClicked) },
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }

        CenteredScrollColumn(
            spacing = 16.dp,
            modifier = Modifier.weight(1f)
        ) {
            BrandHeader()
            OnboardingPager(
                pagerState = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
            PageIndicator(state, onIntent)
            OnboardingButtons(state, onIntent)
            SignUpPrompt(onClick = { onIntent(Intent.SignUpClicked) })
        }
    }
}

@Composable
private fun OnboardingTwoPane(
    state: State,
    pagerState: PagerState,
    onIntent: (Intent) -> Unit
) {
    Row(modifier = Modifier.fillMaxSize()) {
        BrandPanel(
            footerText = stringResource(Res.string.panel_note_session_encryption),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            AuthChip(text = stringResource(Res.string.auth_chip))
            PanelHeading(
                text = stringResource(Res.string.panel_onboarding_heading),
                highlight = stringResource(Res.string.panel_onboarding_heading_highlight)
            )
            PanelDescription(stringResource(Res.string.panel_onboarding_description))
            FeatureChipsRow(
                listOf(
                    stringResource(Res.string.panel_feature_sync),
                    stringResource(Res.string.panel_feature_tracker),
                    stringResource(Res.string.panel_feature_reviews)
                )
            )
        }

        PaneDivider()

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .windowInsetsPadding(
                    WindowInsets.safeContent.only(WindowInsetsSides.End + WindowInsetsSides.Vertical)
                )
                .padding(20.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                SkipButton(
                    onClick = { onIntent(Intent.SkipClicked) },
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }

            CenteredScrollColumn(
                spacing = 20.dp,
                modifier = Modifier.weight(1f)
            ) {
                OnboardingPager(
                    pagerState = pagerState,
                    modifier = Modifier
                        .widthIn(max = 480.dp)
                        .fillMaxWidth()
                        .height(220.dp)
                )
                PageIndicator(state, onIntent)
                OnboardingButtons(
                    state = state,
                    onIntent = onIntent,
                    modifier = Modifier.widthIn(max = 480.dp)
                )
                SignUpPrompt(
                    onClick = { onIntent(Intent.SignUpClicked) },
                    modifier = Modifier.widthIn(max = 480.dp)
                )
            }
        }
    }
}

@Composable
private fun BrandHeader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppLogo()
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(Res.string.app_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SkipButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Text(
        text = stringResource(Res.string.btn_skip),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 14.sp,
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(4.dp)
    )
}

@Composable
private fun OnboardingPager(
    pagerState: PagerState,
    modifier: Modifier = Modifier
) {
    HorizontalPager(
        state = pagerState,
        modifier = modifier
    ) { pageIndex ->
        val page = onboardingPages[pageIndex]

        Card(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = page.emoji, fontSize = 42.sp)

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(page.titleRes),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(page.descRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun PageIndicator(
    state: State,
    onIntent: (Intent) -> Unit
) {
    Row(
        modifier = Modifier.height(24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(state.pageCount) { index ->
            val isSelected = state.currentPage == index
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .height(6.dp)
                    .width(if (isSelected) 24.dp else 6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                    .clickable { onIntent(Intent.PageSelected(index)) }
            )
        }
    }
}

@Composable
private fun OnboardingButtons(
    state: State,
    onIntent: (Intent) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!state.isFirstPage) {
            OutlinedButton(
                onClick = { onIntent(Intent.BackClicked) },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
            ) {
                Text(text = stringResource(Res.string.btn_back), fontSize = 15.sp)
            }
        }

        val glow = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        val buttonShape = RoundedCornerShape(26.dp)

        Button(
            onClick = { onIntent(Intent.NextClicked) },
            modifier = Modifier
                .weight(if (state.isFirstPage) 2f else 1f)
                .height(52.dp)
                .shadow(elevation = 16.dp, shape = buttonShape, ambientColor = glow, spotColor = glow),
            shape = buttonShape,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(
                text = if (state.isLastPage)
                    stringResource(Res.string.btn_start)
                else
                    stringResource(Res.string.btn_next),
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SignUpPrompt(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(Res.string.account_question),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp
        )
        Text(
            text = stringResource(Res.string.btn_signup),
            color = MaterialTheme.colorScheme.primary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable(onClick = onClick)
        )
    }
}