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
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.football.common.R
import com.football.common.extensions.toIntOrDefault
import com.football.common.extensions.toStringOrEmpty
import com.football.model.Player
import com.football.ui.Error
import com.football.ui.ErrorType
import com.football.ui.FavButton
import com.football.ui.NextGreenButton
import com.football.ui.UnFavButton
import designsystem.component.FootImage
import designsystem.component.MinSpace
import designsystem.component.NiaBackground
import designsystem.component.SmallSpace
import designsystem.theme.FootballTheme
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OnboardingPlayerScreen(
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel(),
    onNext: () -> Unit
) {
    var followingLeague by remember { mutableStateOf<List<Int>>(emptyList()) }
    LaunchedEffect(Unit) {
        viewModel.followingTeams().collectLatest {
            followingLeague = it.map { league ->
                league.teamId.toIntOrDefault()
            }

        }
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
                        .padding(5.dp)
                ) {

                    TopAppBar(title = {
                        Text(
                            text = stringResource(id = R.string.favourite_player),
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentWidth(Alignment.Start)
                                .padding(5.dp),
                            fontSize = 22.sp,
                            style = TextStyle(fontWeight = FontWeight.Bold)
                        )
                    })
                    SmallSpace()
                    Text(stringResource(R.string.choose_your_player))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.9f)
                    ) {
                        if(followingLeague.isNotEmpty()){
                            val lazyPagingItems = viewModel.getPlayersForTeams(followingLeague).collectAsLazyPagingItems()
                            LazyColumn(Modifier.fillMaxSize()) {
                                Log.e("OnboardingTeamScreen: Teams ", lazyPagingItems.itemCount.toStringOrEmpty())
                                if (lazyPagingItems.itemCount==0 ) {
                                    return@LazyColumn
                                }

                                val players= lazyPagingItems[0]
                                items(players?.players?.size.toIntOrDefault()) { index ->
                                    val item= players?.players?.get(index)
                                    item?.let {
                                        FollowPlayerItem(leagueItem = item) {
                                            item.let { it1 ->
                                                viewModel.addPlayerToFollowing(
                                                    it1
                                                )
                                            }
                                        }
                                    }
                                }
                                when (lazyPagingItems.loadState.append) {
                                    is LoadState.Loading -> {
                                        item { CircularProgressIndicator(modifier = Modifier.padding(16.dp)) }
                                    }

                                    is LoadState.Error -> {
                                        item {
                                            Error(errorType = ErrorType.PLAYER)
                                        }
                                    }
                                    is LoadState.NotLoading->{
                                       item {
                                           if (lazyPagingItems.itemCount==0){
                                               Error(errorType = ErrorType.PLAYER)

                                           }
                                       }
                                    }

                                    else -> {

                                    }
                                }
                            }
                        }
                    }
                    SmallSpace()
                    NextGreenButton(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        onNext = {
                            viewModel.onboardingCompleted()
                            onNext.invoke()
                        }
                    )
                }
            }
        }


    }
}
@Composable
fun FollowPlayerItem(
    modifier: Modifier = Modifier, leagueItem: Player?, onFollow: (Boolean) -> Unit
) {
    var followed by remember { mutableStateOf(false) }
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
            FootImage(
                url = leagueItem?.photo.toStringOrEmpty(),
                modifier = Modifier.size(30.dp),
                contentDescription = "League"
            )
            Spacer(modifier = Modifier.size(10.dp))
            Text(
                text = leagueItem?.name.toStringOrEmpty(), modifier = Modifier.weight(0.6f)
            )
            Spacer(modifier = Modifier.size(10.dp))

            if (!followed) {
                UnFavButton(onFollowClick = {
                    followed = true
                    onFollow.invoke(it)
                })
            } else {
                FavButton()
            }

        }
    }


}