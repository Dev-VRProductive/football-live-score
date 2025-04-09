package com.football.score.favorites.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.football.common.extensions.toPlayer
import com.football.common.extensions.toStringOrEmpty
import com.football.model.navigation.PlayerNav
import com.football.score.database.model.Player
import com.football.ui.Error
import com.football.ui.ErrorType
import com.football.ui.FavBtn
import designsystem.component.FootImage
import designsystem.component.MinSpace
import designsystem.component.debounceClick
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
                    FollowingPlayerItem(player = it, onPlayerClick = onPlayerClick)
                }

            }
        }
    }
}

@Composable
private fun FollowingPlayerItem(
    player: Player,
    onPlayerClick: (PlayerNav) -> Unit,
    followingViewModel: FavoritesViewModel = hiltViewModel(),

    ) {
    player.apply {
        Column(
            Modifier
                .fillMaxWidth()
                .debounceClick {
                    onPlayerClick.invoke(
                        PlayerNav(
                            id.toStringOrEmpty(),
                            teamId = "",
                            teamName = "",
                            name = name.toStringOrEmpty(),
                            logo = photo.toStringOrEmpty()
                        )
                    )
                }
                .padding(start = 10.dp, end = 10.dp)) {

            Row {
                Box(Modifier.size(60.dp)) {
                    FootImage(
                        url = photo.toStringOrEmpty(),
                        contentDescription = "Photo",
                        modifier = Modifier
                            .size(60.dp)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                    )
                    if (number != null) {
                        Text(
                            text = number.toStringOrEmpty(),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .background(
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    CircleShape
                                )
                                .border(
                                    border = BorderStroke(1.dp, Color.LightGray),
                                    CircleShape
                                )
                                .sizeIn(minWidth = 15.dp, minHeight = 15.dp),
                            textAlign = TextAlign.Center,
                            style = TextStyle(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )

                    }

                }
                Spacer(modifier = Modifier.size(15.dp))
                Column(
                    Modifier
                        .weight(0.8f)
                        .align(Alignment.CenterVertically)
                ) {
                    Text(
                        text = name.toStringOrEmpty(), style = TextStyle(
                            fontSize = 18.sp, fontWeight = FontWeight.Bold
                        )
                    )
                    age?.let {
                        Text(
                            text = "$age yrs", style = TextStyle(
                                fontSize = 16.sp, fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
                FavBtn(
                    onClick = {
                        followingViewModel.removePlayerToFollowing(player.toPlayer())
                    },
                    modifier = Modifier.align(Alignment.CenterVertically),
                )
            }

            MinSpace()
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(), thickness = 1.dp, color = Color.LightGray
            )
        }

    }

}