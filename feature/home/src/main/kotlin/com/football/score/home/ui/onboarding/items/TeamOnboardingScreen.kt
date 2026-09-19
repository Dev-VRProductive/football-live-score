package com.football.score.home.ui.onboarding.items

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.SuggestedTeams
import com.football.model.Team
import com.football.model.Teams
import com.football.score.home.ui.onboarding.OnboardingViewModel
import com.football.ui.Error
import com.football.ui.ErrorType
import com.football.ui.FavUnFavBtn
import designsystem.component.BaseLayout
import designsystem.component.FootImage
import designsystem.component.MinSpace
import designsystem.component.ShimmerLoading
import designsystem.component.SmallSpace
import designsystem.component.TransparentNiaTab
import designsystem.component.TransparentTabRow
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OnboardingTeamScreen(
    modifier: Modifier = Modifier,
    onboardingViewModel: OnboardingViewModel = hiltViewModel()
) {
    val tabs = listOf(
        onboardingViewModel.location.countryFullName ?: "Brazil",
        stringResource(R.string.suggested)
    )
    var tabIndex by remember { mutableIntStateOf(0) }
    val pagerState = rememberPagerState {
        tabs.size
    }
    LaunchedEffect(tabIndex) {
        pagerState.animateScrollToPage(tabIndex)
    }
    LaunchedEffect(key1 = pagerState.currentPage) {
        tabIndex = pagerState.currentPage
    }
    Column(
        Modifier.fillMaxSize()
    ) {
        /* Text(
             stringResource(R.string.choose_your_team), modifier = Modifier.padding(4.dp)
         )*/
        TransparentTabRow(selectedTabIndex = tabIndex) {
            tabs.forEachIndexed { index, title ->
                TransparentNiaTab(
                    selected = tabIndex == index,
                    onClick = { tabIndex = index },
                    text = title
                )
            }
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth(),
        ) { index ->
            when (index) {
                0 -> {
                    CurrentCountryTeams(
                        modifier = Modifier
                            .fillMaxSize()
                    )
                }

                else -> {
                    SuggestedCountryTeams(
                        modifier = Modifier
                            .fillMaxSize(),
                        viewModel = onboardingViewModel
                    )
                }
            }
        }
        SmallSpace()
    }

}

@Composable
fun CurrentCountryTeams(
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    var searchQuery by remember { mutableStateOf("") }
    var currentTeams by remember { mutableStateOf<Result<Teams>>(Result.Loading()) }

    LaunchedEffect(searchQuery) {
        viewModel.getCurrentTeams(searchQuery).collectLatest {
            currentTeams = it
        }
    }

    Column(modifier = modifier) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .background(MaterialTheme.colorScheme.background),
            placeholder = { Text(stringResource(R.string.search_teams)) }
        )
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when (currentTeams) {
                is Result.Error -> {
                    Error(
                        errorType = ErrorType.NoTeamsFound,
                        modifier = Modifier.align(Alignment.Center),
                        throwable = (currentTeams as Result.Error).exception,
                        onRetry = {
                            viewModel.getCurrentTeams(searchQuery)
                        }
                    )
                }

                is Result.Loading -> {
                    ShimmerLoading(
                        modifier = Modifier
                            .size(Dp.Infinity, 100.dp)
                            .padding(5.dp)
                    )
                }

                is Result.Success -> {
                    val items = (currentTeams as Result.Success<Teams>).data.response
                    if (items.isNotEmpty()) {
                        LazyColumn(Modifier.fillMaxSize()) {
                            items(
                                items,
                                key = { team -> team.team?.id ?: team.hashCode() }) { team ->
                                TeamItem(teamItem = team.team)
                            }
                        }
                    } else {
                        Error(
                            errorType = ErrorType.NoTeamsFound,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SuggestedCountryTeams(
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel()
) {

    val suggestedTeams = viewModel.suggestedTeams.collectAsStateWithLifecycle()


    BaseLayout {
        when (suggestedTeams.value) {
            is Result.Error -> {
                Error(errorType = ErrorType.NoTeamsFound)

            }

            is Result.Loading<*> -> {
                ShimmerLoading(
                    modifier = Modifier
                        .size(Dp.Infinity, 100.dp)
                        .padding(5.dp)
                )
            }

            is Result.Success -> {
                val items = (suggestedTeams.value as Result.Success<SuggestedTeams>).data
                if (items.teams.isNullOrEmpty()) {
                    Error(errorType = ErrorType.NoTeamsFound)

                } else {
                    LazyColumn {
                        items(
                            items.teams,
                            key = { suggestedTeam ->
                                suggestedTeam?.id ?: suggestedTeam.hashCode()
                            }) { suggestedTeam ->
                            TeamItem(teamItem = suggestedTeam)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TeamItem(
    modifier: Modifier = Modifier,
    teamItem: Team?,
    onboardingViewModel: OnboardingViewModel = hiltViewModel(),
) {
    val favorite by onboardingViewModel.favoriteTeams.collectAsState()

    // Ensure `isFollowing` updates reactively when `favoriteLeagues` changes
    val isFollowing = remember(favorite, teamItem?.id) {
        teamItem?.id?.let { favorite.contains(it.toStringOrEmpty()) } == true
    }

    val toggleFavorite: () -> Unit = {
        teamItem?.let { team ->
            if (isFollowing) {
                onboardingViewModel.removeTeamFromFollowing(team)
            } else {
                onboardingViewModel.addTeamToFollowing(team)
            }
        }
    }

    val rowBackgroundColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isFollowing) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface,
        animationSpec = androidx.compose.animation.core.tween(250),
        label = "team_bg_anim"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(5.dp)
            .fillMaxWidth()
            .background(rowBackgroundColor)
            .clickable { toggleFavorite() }
    ) {
        MinSpace()
        FootImage(
            url = teamItem?.logo.toStringOrEmpty(),
            modifier = Modifier.size(50.dp),
            contentDescription = "League"
        )
        Spacer(modifier = Modifier.size(10.dp))
        Text(
            text = teamItem?.name.toStringOrEmpty(), modifier = Modifier.weight(0.6f)
        )
        Spacer(modifier = Modifier.size(10.dp))

        teamItem?.let {
            FavUnFavBtn(
                onFollowClick = { toggleFavorite() },
                modifier = Modifier.align(Alignment.CenterVertically),
                isFollowing = isFollowing
            )
        }

    }
}


