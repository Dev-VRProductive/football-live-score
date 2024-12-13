package com.football.score.league.detail.tabItem

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.football.common.R
import com.football.common.extensions.formatTimeStamp
import com.football.common.extensions.toDateFormat
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.AdItem
import com.football.model.Fixtures
import com.football.model.HideAll
import com.football.model.LeagueDateResponse
import com.football.model.LeagueResponse
import com.football.model.ListItem
import com.football.score.ads.ui.AdmobAdaptiveInline
import com.football.score.league.detail.LeagueDetailViewModel
import com.football.score.matches.ui.list.FixtureItems
import com.football.ui.Error
import com.football.ui.ErrorType
import designsystem.component.CommonPullToRefresh
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch


@Composable
fun LeagueMatchesScreen(
    modifier: Modifier = Modifier,
    leagueId: String,
    season: String,
    viewModel: LeagueDetailViewModel = hiltViewModel(),
    onFixtureClick: (String) -> Unit
) {
    var isRefreshing by remember { mutableStateOf(false) }
    var fixtures by remember { mutableStateOf<Result<List<ListItem>>>(Result.Loading()) }

    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        // Initial fetch
        viewModel.getMatches(leagueId = leagueId.toInt(), season = season.toInt()).collectLatest {
            fixtures = it
        }
    }
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            viewModel.getMatches(leagueId = leagueId.toInt(), season = season.toInt())
                .collectLatest {
                    fixtures = it
                    delay(1000)
                    isRefreshing = false
                }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.getMatches(leagueId = leagueId.toInt(), season = season.toInt()).collectLatest {
            fixtures = it
        }
    }
    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (fixtures) {
            is Result.Error -> {
                Error(errorType = ErrorType.MATCHES)

            }

            is Result.Success -> {
                val matches = (fixtures as Result.Success).data
                if (matches.isNotEmpty()) {
                    LeagueFixturesList(
                        fixtures = matches, onFixtureClick = onFixtureClick
                    )
                } else {
                    Error(errorType = ErrorType.MATCHES)
                }
            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
fun LeagueFixturesList(
    modifier: Modifier = Modifier, fixtures: List<ListItem>, onFixtureClick: (String) -> Unit
) {

    LazyColumn {
        items(fixtures) { fixture ->
            if (fixture is AdItem) {
                AdmobAdaptiveInline()
            } else if (fixture is LeagueDateResponse) {
                LeagueFixturesItem(
                    leagueItem = fixture,
                    onFixtureClick = onFixtureClick
                )
            }
        }
    }
}


@Composable
fun LeagueFixturesItem(
    modifier: Modifier = Modifier, leagueItem: LeagueDateResponse, onFixtureClick: (String) -> Unit
) {


    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(5.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(3.dp)
                .fillMaxWidth()

        ) {

            Text(text = leagueItem.date.toStringOrEmpty(), modifier = Modifier.padding(10.dp))
            leagueItem.leagueFixtures?.forEach { fixtures ->
                fixtures.apply {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(6.dp)
                            .align(Alignment.CenterHorizontally)
                            .clickable {
                                onFixtureClick.invoke(fixtures.fixture?.id.toStringOrEmpty())
                            },
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .weight(0.3f)
                        ) {
                            Text(
                                text = teams?.away?.name.toStringOrEmpty(), fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.size(5.dp))
                            AsyncImage(
                                model = teams?.away?.logo.toStringOrEmpty(),
                                contentDescription = "Away",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .weight(0.3f),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (fixture?.status?.short.toStringOrEmpty() == "NS") {
                                Text(
                                    text = fixture?.timestamp?.formatTimeStamp()
                                        .toStringOrEmpty(),
                                    color = Color.LightGray,
                                    textAlign = TextAlign.Center,
                                    fontSize = 14.sp
                                )

                            } else if (goals != null && goals?.home != null && goals?.away != null) {
                                val color = Color.Transparent

                                Box(
                                    modifier = Modifier
                                        .background(
                                            color, RoundedCornerShape(10.dp)
                                        )
                                        .padding(
                                            start = 6.dp, end = 6.dp, top = 1.dp, bottom = 1.dp
                                        )
                                ) {
                                    Text(
                                        text = "${goals?.home.toStringOrEmpty()} - ${goals?.away.toStringOrEmpty()}",
                                        color = Color.White,
                                        textAlign = TextAlign.Center,
                                        fontSize = 14.sp
                                    )
                                }
                            } else {
                                Text(
                                    text = fixture?.status?.long.toStringOrEmpty(),
                                    textAlign = TextAlign.Center,
                                    fontSize = 14.sp,
                                    style = TextStyle(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                        Row(
                            Modifier.weight(0.3f), horizontalArrangement = Arrangement.End
                        ) {

                            Text(
                                text = teams?.home?.name.toStringOrEmpty(), fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.size(5.dp))
                            AsyncImage(
                                model = teams?.home?.logo.toStringOrEmpty(),
                                contentDescription = "Home",
                                modifier = Modifier.size(20.dp)
                            )
                        }


                    }
                }
            }

        }
    }
}