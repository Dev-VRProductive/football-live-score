package com.football.score.favorites.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.football.common.extensions.toLeague
import com.football.common.extensions.toStringOrEmpty
import com.football.score.database.model.League
import com.football.ui.Error
import com.football.ui.ErrorType
import com.football.ui.FavBtn
import designsystem.component.MinSpace
import designsystem.component.SmallSpace
import designsystem.component.SmallTeamIcon
import designsystem.component.debounceClick
import kotlinx.coroutines.flow.collectLatest

@Composable
fun FavoritesLeague(
    modifier: Modifier = Modifier,
    onLeagueClick: (com.football.model.League) -> Unit,
    followingViewModel: FavoritesViewModel = hiltViewModel()
) {
    var response by remember {
        mutableStateOf<List<League>>(emptyList())
    }
    LaunchedEffect(Unit) {
        followingViewModel.getAllLeagues().collectLatest {
            response = it
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {

        if (response.isEmpty()) {
            Error(
                modifier = Modifier.align(Alignment.Center),
                errorType = ErrorType.FOLLOWING
            )
        } else {
            LazyColumn(
                modifier = modifier.fillMaxSize()
            ) {
                items(response) {
                    FollowingLeagueItem(league = it, onLeagueClick = onLeagueClick)
                }

            }
        }
    }

}

@Composable
private fun FollowingLeagueItem(
    modifier: Modifier = Modifier,
    league: League,
    onLeagueClick: (com.football.model.League) -> Unit,
    followingViewModel: FavoritesViewModel = hiltViewModel()
) {
    league.apply {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp)
                .debounceClick {
                    onLeagueClick.invoke(
                        com.football.model.League(
                            name = name,
                            id = id,
                            logo = logo
                        )
                    )

                }) {
            MinSpace()

            Row {
                SmallTeamIcon(
                    url = logo.toStringOrEmpty(),
                    contentDescription = "Away",
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .align(Alignment.CenterVertically)
                )
                SmallSpace()
                Text(
                    text = name.toStringOrEmpty(),
                    modifier = Modifier
                        .weight(0.8f)
                        .align(alignment = Alignment.CenterVertically),
                    style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)
                )
                FavBtn(
                    onClick = {
                        followingViewModel.removeLeagueToFollowing(league.toLeague())
                    },
                    modifier = Modifier.align(Alignment.CenterVertically),
                )
            }
            MinSpace()
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 2.dp,
                color = Color.LightGray
            )

        }

    }

}