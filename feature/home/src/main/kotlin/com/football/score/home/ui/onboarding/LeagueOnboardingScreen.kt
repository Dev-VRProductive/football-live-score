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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.football.common.R
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Leagues
import com.football.model.ListItem
import com.football.ui.Error
import com.football.ui.ErrorType
import com.football.ui.FollowingThemeButton
import com.football.ui.NextGreenButton
import com.football.ui.UnFollowingThemeButton
import designsystem.component.MinSpace
import designsystem.component.NiaBackground
import designsystem.component.SmallSpace
import designsystem.theme.FootballTheme
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OnboardingLeagueScreen(
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel(),
    onNext: () -> Unit
) {

    val leagues = viewModel.leagues.collectAsStateWithLifecycle(Result.Loading())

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
                            text = stringResource(id = R.string.favorite_league),
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentWidth(Alignment.Start)
                                .padding(5.dp),
                            fontSize = 22.sp,
                            style = TextStyle(fontWeight = FontWeight.Bold)
                        )
                    })
                    SmallSpace()
                    Text(stringResource(R.string.choose_your_league))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.9f)
                    ) {
                        when (leagues.value) {
                            is Result.Error -> {
                                Error(
                                    errorType = ErrorType.NoResult,
                                    modifier = Modifier.align(Alignment.Center)
                                )

                            }

                            is Result.Loading<*> -> {
                                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                            }

                            is Result.Success<*> -> {
                                val items = (leagues.value as Result.Success<List<ListItem>>).data
                                Log.e("LeagueScreen: ", items.size.toString())
                                if (items.isEmpty()) {
                                    Error(errorType = ErrorType.NoResult)
                                } else {
                                    LazyColumn {
                                        items(items) { leagueItem ->

                                            when (leagueItem) {
                                                is Leagues.Response -> {
                                                    FollowLeagueItem(leagueItem = leagueItem) {
                                                        leagueItem.league?.let { it1 ->
                                                            viewModel.addLeagueToFollowing(
                                                                it1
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
                    }
                    SmallSpace()
                    NextGreenButton(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        onNext = onNext
                    )
                }
            }
        }


    }
}

@Composable
fun FollowLeagueItem(
    modifier: Modifier = Modifier, leagueItem: Leagues.Response?,
    onboardingViewModel: OnboardingViewModel = hiltViewModel(),onFollow: (Boolean) -> Unit
) {


    var followed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onboardingViewModel.isLeagueFollowed(leagueId = leagueItem?.league?.id.toStringOrEmpty())
            .collectLatest {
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
                model = leagueItem?.league?.logo.toStringOrEmpty(),
                modifier = Modifier.size(30.dp),
                contentDescription = "League"
            )
            Spacer(modifier = Modifier.size(10.dp))
            Text(
                text = "${leagueItem?.country?.name.toStringOrEmpty()} - ${leagueItem?.league?.name.toStringOrEmpty()}",
                modifier = Modifier.weight(0.6f)
            )
            if (!followed) {
                UnFollowingThemeButton(onFollowClick = {
                    onFollow.invoke(it)
                })
            } else {
                FollowingThemeButton()
            }

        }
    }


}