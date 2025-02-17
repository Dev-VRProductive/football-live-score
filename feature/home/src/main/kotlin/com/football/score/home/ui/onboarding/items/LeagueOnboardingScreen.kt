package com.football.score.home.ui.onboarding.items

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Leagues
import com.football.model.ListItem
import com.football.score.home.ui.onboarding.OnboardingViewModel
import com.football.ui.Error
import com.football.ui.ErrorType
import com.football.ui.FavUnFavBtn
import designsystem.F11Card
import designsystem.component.FootImage
import designsystem.component.MinSpace
import kotlinx.coroutines.flow.collectLatest

@Composable
fun OnboardingLeagueScreen(
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val leaguesState by viewModel.leagues.collectAsStateWithLifecycle(Result.Loading())

    viewModel.fetchLeagues()
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (leaguesState) {
            is Result.Loading -> {
                CircularProgressIndicator()
            }

            is Result.Error -> {
                val error = (leaguesState as Result.Error).exception
                Error(errorType = ErrorType.NoResult, throwable = error) {
                    viewModel.fetchLeagues() // Trigger refresh
                }
            }

            is Result.Success -> {
                val items =
                    (leaguesState as Result.Success<Pair<List<ListItem>, List<ListItem>>>).data

                if (items.first.isEmpty()) {
                    Error(errorType = ErrorType.NoResult)
                } else {
                    LazyColumn {
                        items(items.second) { item ->
                            if (item is Leagues.Response) {
                                F11Card(
                                    modifier = Modifier
                                        .padding(top = 5.dp, bottom = 5.dp)
                                ) {
                                    LeagueItem(leagueItem = item, viewModel)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeagueItem(
    leagueItem: Leagues.Response,
    viewModel: OnboardingViewModel
) {
    var isFollowed by remember { mutableStateOf(false) }

    // Observe if the league is already followed
    LaunchedEffect(isFollowed) {
        viewModel.isLeagueFollowed(leagueId = leagueItem.league?.id.toStringOrEmpty())
            .collectLatest {
                it?.let {
                    isFollowed = true
                }
            }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        MinSpace()
        FootImage(
            url = leagueItem.league?.logo.toStringOrEmpty(),
            modifier = Modifier.size(50.dp),
            contentDescription = "League Logo"
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "${leagueItem.country?.name.toStringOrEmpty()} - ${leagueItem.league?.name.toStringOrEmpty()}",
            modifier = Modifier.weight(1f)
        )
        FavUnFavBtn(
            onFollowClick = {
                if (it) {
                    leagueItem.league?.let {
                        viewModel.addLeagueToFollowing(it)
                        isFollowed = true
                    }
                } else {
                    isFollowed = false
                }
            }, modifier = Modifier.align(Alignment.CenterVertically),
            isFollowing = isFollowed
        )

    }
}
