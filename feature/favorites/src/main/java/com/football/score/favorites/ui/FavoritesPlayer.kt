package com.football.score.favorites.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.football.common.extensions.toStringOrEmpty
import com.football.model.navigation.PlayerNav
import com.football.score.database.model.Player
import com.football.ui.Error
import com.football.ui.ErrorType
import designsystem.component.SmallSpace
import designsystem.component.SmallTeamIcon
import designsystem.theme.FootballTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun FollowingPlayer(
    modifier: Modifier = Modifier,
    followingViewModel: FavoritesViewModel = hiltViewModel(),
    onPlayerClick: (PlayerNav) -> Unit
) {
    var response by remember {
        mutableStateOf<List<Player>>(emptyList())
    }
    LaunchedEffect(Unit) {
        followingViewModel.getAllPlayers().collectLatest {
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
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = modifier.fillMaxSize()
                    ) {
                        items(response) {
                            FollowingPlayerItem(player = it, onPlayerClick = onPlayerClick)
                        }

                    }
                }
            }
        }
    }
}

@Composable
private fun FollowingPlayerItem(
    modifier: Modifier = Modifier,
    player: Player,
    onPlayerClick: (PlayerNav) -> Unit
) {
    player.apply {
        Card(
            modifier = modifier
                .width(250.dp)
                .fillMaxWidth()
                .padding(5.dp),
            onClick = {
                onPlayerClick.invoke(
                    PlayerNav(
                        playerId.toStringOrEmpty(),
                        teamId = "",
                        teamName = "",
                        name = name.toStringOrEmpty(),
                        logo = photo.toStringOrEmpty()
                    )
                )
            }

        ) {
            Column(Modifier.padding(10.dp)) {
                SmallTeamIcon(
                    url = photo.toStringOrEmpty(),
                    contentDescription = "Away",
                    modifier = Modifier.size(40.dp).clip(CircleShape)
                )
                SmallSpace()
                Text(
                    text = name.toStringOrEmpty(),
                    style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium)
                )
            }
        }
    }

}