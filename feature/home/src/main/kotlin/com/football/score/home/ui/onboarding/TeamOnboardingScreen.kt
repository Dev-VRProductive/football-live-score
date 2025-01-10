package com.football.score.home.ui.onboarding

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import coil.compose.AsyncImage
import com.football.common.R
import com.football.common.extensions.toIntOrDefault
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Player
import com.football.model.Team
import com.football.model.Teams
import com.football.score.matches.ui.list.MatchListing
import com.football.ui.Error
import com.football.ui.ErrorType
import com.football.ui.FollowingThemeButton
import com.football.ui.NextGreenButton
import com.football.ui.UnFollowingThemeButton
import designsystem.component.MinSpace
import designsystem.component.NiaBackground
import designsystem.component.NiaScrollableTabRow
import designsystem.component.NiaTab
import designsystem.component.NiaTabRow
import designsystem.component.SmallSpace
import designsystem.component.TransparentTabRow
import designsystem.theme.FootballTheme
import kotlinx.coroutines.flow.collectLatest
import java.util.Locale

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OnboardingTeamScreen(
    modifier: Modifier = Modifier,
    onNext: () -> Unit

) {
    val tabs = listOf(Locale.getDefault().displayCountry, stringResource(R.string.suggested))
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
    FootballTheme {
        NiaBackground {

            Scaffold(
                modifier = Modifier.semantics {
                    testTagsAsResourceId = true
                },
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onBackground,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
            ) { common ->
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(top = common.calculateTopPadding())
                ) {
                    TopAppBar(title = {
                        Text(
                            text = stringResource(id = R.string.favourite_team),
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentWidth(Alignment.Start)
                                .padding(5.dp),
                            fontSize = 22.sp,
                            style = TextStyle(fontWeight = FontWeight.Bold)
                        )
                    })
                    /* Text(
                         stringResource(R.string.choose_your_team), modifier = Modifier.padding(4.dp)
                     )*/
                    TransparentTabRow(selectedTabIndex = tabIndex) {
                        tabs.forEachIndexed { index, title ->
                            NiaTab(
                                selected = tabIndex == index,
                                onClick = { tabIndex = index },
                                text = title
                            )
                        }
                    }
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.9f),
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
                    NextGreenButton(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        onNext = onNext
                    )
                    SmallSpace()
                }
            }
        }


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

    Box(modifier = modifier) {
        when (currentTeams) {
            is Result.Error -> {
                Error(errorType = ErrorType.NoResult)
            }

            is Result.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }

            is Result.Success -> {
                val items = (currentTeams as Result.Success<Teams>).data.response
                if (items.isNotEmpty()) {
                    LazyColumn {
                        items(items) { team ->
                            FollowTeamItem(teamItem = team.team) {
                                team.team?.let { it1 ->
                                    viewModel.addTeamToFollowing(
                                        it1
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Error(errorType = ErrorType.NoResult)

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
            if (it.isEmpty()){
                suggestedCountries= arrayListOf("Brazil")
            }else{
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
                val item = lazyPagingItems.get(index)
                item?.apply {
                    FollowTeamItem(teamItem = team) {
                        team?.let { it1 ->
                            viewModel.addTeamToFollowing(
                                it1
                            )
                        }
                    }
                }
            }
            when (lazyPagingItems.loadState.append) {
                is LoadState.Loading -> {
                    item { CircularProgressIndicator(modifier = Modifier.padding(16.dp),) }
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
fun FollowTeamItem(
    modifier: Modifier = Modifier,
    teamItem: Team?,
    onboardingViewModel: OnboardingViewModel = hiltViewModel(),
    onFollow: (Boolean) -> Unit
) {
    var followed by remember { mutableStateOf(false) }


    LaunchedEffect(Unit) {
        onboardingViewModel.isTeamFollowed(teamId = teamItem?.id.toStringOrEmpty()).collectLatest {
            it?.let {
                followed = true
            }
        }
    }
    Card(
        Modifier
            .fillMaxWidth()
            .padding(5.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,

            modifier = Modifier
                .padding(5.dp)
                .fillMaxWidth()
        ) {
            MinSpace()
            AsyncImage(
                model = teamItem?.logo.toStringOrEmpty(),
                modifier = Modifier.size(30.dp),
                contentDescription = "League"
            )
            Spacer(modifier = Modifier.size(10.dp))
            Text(
                text = teamItem?.name.toStringOrEmpty(), modifier = Modifier.weight(0.6f)
            )
            Spacer(modifier = Modifier.size(10.dp))

            if (!followed) {
                UnFollowingThemeButton(onFollowClick = {
                    followed = true
                    onFollow.invoke(it)
                })
            } else {
                FollowingThemeButton()
            }

        }
    }


}

