package com.football.score.home.ui.onboarding.items

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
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
import designsystem.component.ShimmerLoading

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingLeagueScreen(
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val leaguesState by viewModel.leagues.collectAsStateWithLifecycle(Result.Loading())
    val favoriteLeagues by viewModel.favoriteLeagues.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf(TextFieldValue("")) } // Search state

    LaunchedEffect(Unit) {
        viewModel.fetchLeagues()
    }

    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (leaguesState) {
            is Result.Loading -> {
                ShimmerLoading(
                    modifier = Modifier
                        .size(Dp.Infinity, 100.dp)
                        .padding(5.dp)
                )
            }

            is Result.Error -> {
                val error = (leaguesState as Result.Error).exception
                Error(errorType = ErrorType.NoResult, throwable = error) {
                    viewModel.fetchLeagues() // Retry on error
                }
            }

            is Result.Success -> {
                val items =
                    (leaguesState as Result.Success<Pair<List<ListItem>, List<ListItem>>>).data

                if (items.first.isEmpty()) {
                    Error(errorType = ErrorType.NoResult)
                } else {
                    val filteredLeagues = remember(items.second, searchQuery.text, favoriteLeagues) {
                        items.second.filter { item ->
                            item is Leagues.Response &&
                                    (item.league?.name?.contains(
                                        searchQuery.text,
                                        ignoreCase = true
                                    ) == true ||
                                            item.country?.name?.contains(
                                                searchQuery.text,
                                                ignoreCase = true
                                            ) == true)
                        }.sortedWith(
                            compareByDescending { item ->
                                val id = (item as? Leagues.Response)?.league?.id?.toStringOrEmpty()
                                id != null && favoriteLeagues.contains(id)
                            }
                        )
                    }

                    LazyColumn(Modifier.fillMaxSize()) {
                        stickyHeader {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text(stringResource(com.football.common.R.string.search_leagues)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp)
                                    .background(MaterialTheme.colorScheme.background)
                            )
                        }

                        items(
                            items = filteredLeagues,
                            key = { item ->
                                (item as? Leagues.Response)?.league?.id ?: item.hashCode()
                            },
                            contentType = { "LeagueItem" }
                        ) { item ->
                            if (item is Leagues.Response) {
                                val isFollowing = item.league?.id?.let { favoriteLeagues.contains(it.toStringOrEmpty()) } == true
                                F11Card(
                                    modifier = Modifier
                                        .padding(top = 5.dp, bottom = 5.dp)
                                ) {
                                    LeagueItem(
                                        leagueItem = item,
                                        isFollowing = isFollowing,
                                        onToggleFavorite = { league ->
                                            if (isFollowing) {
                                                viewModel.removeLeagueFromFollowing(league)
                                            } else {
                                                viewModel.addLeagueToFollowing(league)
                                            }
                                        }
                                    )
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
    isFollowing: Boolean,
    onToggleFavorite: (com.football.model.League) -> Unit
) {
    val toggleFavorite: () -> Unit = {
        leagueItem.league?.let { league ->
            onToggleFavorite(league)
        }
    }

    val rowBackgroundColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isFollowing) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface,
        animationSpec = androidx.compose.animation.core.tween(250),
        label = "league_bg_anim"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBackgroundColor)
            .clickable { toggleFavorite() }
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
            onFollowClick = { toggleFavorite() },
            modifier = Modifier.align(Alignment.CenterVertically),
            isFollowing = isFollowing
        )

    }
}
