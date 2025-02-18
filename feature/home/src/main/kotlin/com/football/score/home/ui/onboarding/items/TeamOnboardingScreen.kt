package com.football.score.home.ui.onboarding.items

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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.football.common.R
import com.football.common.Utils
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Team
import com.football.model.Teams
import com.football.score.home.ui.onboarding.OnboardingViewModel
import com.football.ui.Error
import com.football.ui.ErrorType
import com.football.ui.FavUnFavBtn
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
    modifier: Modifier = Modifier
) {
    val tabs = listOf(Utils.getLocalCountry(), stringResource(R.string.suggested))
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
                            .fillMaxSize()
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
    var currentTeams by remember { mutableStateOf<Result<Teams>>(Result.Loading()) }
    LaunchedEffect(Unit) {
        viewModel.getCurrentTeams().collectLatest {
            currentTeams = it
        }
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        when (currentTeams) {
            is Result.Error -> {
                Error(
                    errorType = ErrorType.NoTeamsFound,
                    modifier = Modifier.align(Alignment.Center),
                    throwable = (currentTeams as Result.Error).exception,
                    onRetry = {

                    }
                )
            }

            is Result.Loading -> {
                ShimmerLoading(
                    modifier = Modifier
                        .size(Dp.Infinity, 100.dp)
                        .padding(5.dp) // Adjust size as needed
                )
            }

            is Result.Success -> {
                val items = (currentTeams as Result.Success<Teams>).data.response
                if (items.isNotEmpty()) {
                    LazyColumn(Modifier.fillMaxSize()) {
                        items(items) { team ->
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

@Composable
fun SuggestedCountryTeams(
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel()
) {

    var suggestedCountries by remember { mutableStateOf<List<String>>(listOf()) }

    LaunchedEffect(Unit) {
        viewModel.getSuggestedCountries().collectLatest {
            if (it.isEmpty()) {
                suggestedCountries = arrayListOf("Brazil")
            } else {
                suggestedCountries = ArrayList(
                    it.removePrefix("[")
                        .removeSuffix("]")
                        .split(", ")
                )
            }
        }

    }

    if (suggestedCountries.isNotEmpty()) {

        val lazyPagingItems =
            viewModel.getSuggestedTeams(suggestedCountries).collectAsLazyPagingItems()
        LazyColumn(modifier) {

            items(lazyPagingItems.itemCount) { index ->
                val item = lazyPagingItems[index]
                item?.apply {
                    TeamItem(teamItem = team)
                }
            }
            when (lazyPagingItems.loadState.append) {
                is LoadState.Loading -> {
                    item {
                        ShimmerLoading(
                            modifier = Modifier
                                .size(Dp.Infinity, 100.dp)
                                .padding(5.dp) // Adjust size as needed
                        )
                    }
                }

                is LoadState.Error -> {
                    item {
                        Error(errorType = ErrorType.PLAYER)
                    }
                }

                else -> {}
            }
        }
    }


}

@Composable
fun TeamItem(
    modifier: Modifier = Modifier,
    teamItem: Team?,
    onboardingViewModel: OnboardingViewModel = hiltViewModel(), ) {
    val favorite by onboardingViewModel.favoriteTeams.collectAsState()

    // Ensure `isFollowing` updates reactively when `favoriteLeagues` changes
    val isFollowing = remember(favorite, teamItem?.id) {
        teamItem?.id?.let { favorite.contains(it.toStringOrEmpty()) } == true
    }

    LaunchedEffect(teamItem?.id) {
        teamItem?.id?.let { onboardingViewModel.checkTeamFavorite(it.toStringOrEmpty()) }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,

        modifier = Modifier
            .padding(5.dp)
            .fillMaxWidth()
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
                onFollowClick = {
                    if (it) {
                        onboardingViewModel.addTeamToFollowing(teamItem)
                    } else {
                        onboardingViewModel.removeTeamFromFollowing(teamItem)
                    }
                }, modifier = Modifier.align(Alignment.CenterVertically),
                isFollowing = isFollowing
            )
        }

    }


}

