package com.football.score.home.ui.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.football.common.R
import com.football.score.home.ui.onboarding.items.OnboardingLeagueScreen
import com.football.score.home.ui.onboarding.items.OnboardingPlayerScreen
import com.football.score.home.ui.onboarding.items.OnboardingTeamScreen
import designsystem.component.MinSpace
import designsystem.component.NiaChip
import designsystem.component.Space
import designsystem.component.SplitHubButton
import designsystem.component.SplitOutlinedButton
import designsystem.theme.FootballTheme


@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    onNavigateToHome: () -> Unit,
    onboardingViewModel: OnboardingViewModel = hiltViewModel()
) {
    val pagerState = rememberPagerState {
        3
    }
    var items = listOf(
        stringResource(R.string.leagues),
        stringResource(R.string.teams),
        stringResource(R.string.players)
    )
    var tabIndex by remember { mutableIntStateOf(0) }
    var itemType by remember { mutableStateOf(items[0]) }
    LaunchedEffect(Unit) {
        onboardingViewModel.apply {
            getLocation()
        }
    }

    Scaffold(
        modifier = Modifier
            .navigationBarsPadding()
            .statusBarsPadding()
            .semantics {
                testTagsAsResourceId = true
            },
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        contentWindowInsets = WindowInsets(10, 0, 10, 0),
        snackbarHost = { },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .statusBarsPadding()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Horizontal,
                    ),
                )
        ) {
            Space()

            Text(
                stringResource(R.string.you_are_almost_there),
                style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            MinSpace()
            Text(
                stringResource(R.string.choose_your_team, itemType.lowercase()),
                style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Light),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                items.forEachIndexed { index, title ->
                    NiaChip(
                        modifier = Modifier
                            .wrapContentWidth()
                            .wrapContentHeight()
                            .padding(5.dp),
                        selected = pagerState.currentPage == index,
                        onSelectedChange = {
                            tabIndex = index
                        }) {
                        Text(text = title, textAlign = TextAlign.Center)
                    }
                }
            }

            // Horizontal Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                when (page) {
                    0 -> LeaguesPage()
                    1 -> TeamsPage(onboardingViewModel)
                    2 -> PlayersPage()
                }
            }
            PageIndicator(
                pageCount = 3,
                currentPage = pagerState.currentPage
            )
            LaunchedEffect(pagerState.currentPage) {
                tabIndex = pagerState.currentPage
                itemType = items[tabIndex]  // Ensure itemType updates on swipe

                // Lazy load suggested items depending on current page to prevent simultaneous 429 burst requests
                when (pagerState.currentPage) {
                    1 -> onboardingViewModel.getSuggestedTeams()
                    2 -> onboardingViewModel.getSuggestedPlayers()
                }
            }

            LaunchedEffect(tabIndex) {
                pagerState.animateScrollToPage(tabIndex)
            }
            Row {
                SplitOutlinedButton(
                    onClick = {
                        onboardingViewModel.onboardingCompleted()
                        onboardingViewModel.logEventForSkipForOnboarding()
                        onNavigateToHome.invoke()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp)
                ) {
                    Text(
                        stringResource(R.string.skip),
                        fontSize = 14.sp,
                        style = TextStyle(
                            textDecoration = TextDecoration.Underline
                        )
                    )
                }

                SplitHubButton(
                    onClick = {
                        if (pagerState.currentPage < 2) {
                            tabIndex = pagerState.currentPage + 1
                        } else {
                            onboardingViewModel.onboardingCompleted()
                            onNavigateToHome.invoke()
                            // Handle continue action
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp)
                ) {
                    Text(
                        if (pagerState.currentPage == 2) stringResource(R.string.continue_text) else stringResource(
                            R.string.next
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun PageIndicator(pageCount: Int, currentPage: Int) {
    val selectedColor = MaterialTheme.colorScheme.primary
    val deselectedColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            Canvas(
                modifier = Modifier
                    .size(if (index == currentPage) 16.dp else 12.dp)
                    .padding(4.dp)
            ) {
                drawCircle(
                    color = if (index == currentPage) selectedColor
                    else deselectedColor
                )
            }
        }
    }
}

@Composable
fun LeaguesPage() {
    OnboardingLeagueScreen()
}

@Composable
fun TeamsPage(onboardingViewModel: OnboardingViewModel) {
    OnboardingTeamScreen(onboardingViewModel = onboardingViewModel)
}

@Composable
fun PlayersPage() {
    OnboardingPlayerScreen()
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "OnboardingPageIndicator (Light)", showBackground = true)
@Preview(
    name = "OnboardingPageIndicator (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun PageIndicatorPreview() {
    FootballTheme {
        Surface {
            PageIndicator(pageCount = 3, currentPage = 0)
        }
    }
}

@Preview(name = "OnboardingLeaguesPage (Light)", showBackground = true)
@Preview(
    name = "OnboardingLeaguesPage (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun LeaguesPagePreview() {
    FootballTheme {
        Surface {
            LeaguesPage()
        }
    }
}