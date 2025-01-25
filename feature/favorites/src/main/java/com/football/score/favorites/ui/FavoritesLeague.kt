package com.football.score.favorites.ui

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Surface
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
import com.football.common.extensions.toStringOrEmpty
import com.football.score.database.model.League
import com.football.ui.Error
import com.football.ui.ErrorType
import designsystem.component.SmallSpace
import designsystem.component.SmallTeamIcon
import designsystem.theme.FootballTheme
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
    FootballTheme {
        Surface {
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
    }

}

@Composable
private fun FollowingLeagueItem(
    modifier: Modifier = Modifier,
    league: League,
    onLeagueClick: (com.football.model.League) -> Unit
) {
    league.apply {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(10.dp)
                .clickable {
                    onLeagueClick.invoke(
                        com.football.model.League(
                            name = name,
                            id = leagueId,
                            logo = logo
                        )
                    )

                }) {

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
                    modifier = Modifier.align(alignment = Alignment.CenterVertically),
                    style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)
                )

            }
            SmallSpace()
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 2.dp,
                color = Color.LightGray
            )

        }

    }

}