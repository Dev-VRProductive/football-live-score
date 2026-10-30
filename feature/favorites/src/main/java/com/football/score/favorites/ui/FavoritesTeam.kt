package com.football.score.favorites.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.football.common.extensions.toStringOrEmpty
import com.football.model.Team
import com.football.model.navigation.TeamNav
import com.football.ui.Error
import com.football.ui.ErrorType
import com.football.ui.FavBtn
import designsystem.F11Card
import designsystem.component.MinSpace
import designsystem.component.SmallTeamIcon
import designsystem.component.debounceClick
import designsystem.theme.FootballTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun FavoritesTeam(
    modifier: Modifier = Modifier,
    onTeamClick: (TeamNav) -> Unit,
    followingViewModel: FavoritesViewModel = hiltViewModel()
) {
    var response by remember {
        mutableStateOf<List<Team>>(emptyList())
    }
    LaunchedEffect(Unit) {
        followingViewModel.getAllTeams().collectLatest {
            response = it
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (response.isEmpty()) {
            Error(
                modifier = Modifier.align(Alignment.Center), errorType = ErrorType.FOLLOWING
            )
        } else {
            LazyVerticalGrid(
                modifier = modifier
                    .fillMaxSize()
                    .padding(top = 10.dp),
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)

            ) {
                items(
                    items = response,
                    key = { it.id ?: it.hashCode() },
                    contentType = { "team_grid_item" }
                ) { team ->
                    FavoriteTeamItem(
                        team = team,
                        onTeamClick = onTeamClick,
                        onRemove = { followingViewModel.removeTeamToFollowing(team) }
                    )
                }
            }
        }

    }

}

@Composable
private fun FavoriteTeamItem(
    modifier: Modifier = Modifier,
    team: Team,
    onTeamClick: (TeamNav) -> Unit,
    onRemove: () -> Unit
) {
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        shape = RoundedCornerShape(8.dp),
    ) {
        team.apply {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                FavBtn(
                    onClick = onRemove,
                    modifier = Modifier
                        .padding(4.dp)
                        .align(Alignment.TopEnd),
                )
                Column(
                    modifier = modifier
                        .align(Alignment.Center)
                        .padding(start = 10.dp, end = 10.dp)
                        .debounceClick {
                            onTeamClick.invoke(
                                TeamNav(
                                    id = id.toStringOrEmpty(), name = name, logo = logo
                                )
                            )

                        }) {
                    SmallTeamIcon(
                        url = logo.toStringOrEmpty(),
                        contentDescription = "Away",
                        modifier = Modifier
                            .size(50.dp)
                            .align(Alignment.CenterHorizontally)
                    )

                    MinSpace()
                    Text(
                        text = name.toStringOrEmpty(),
                        modifier = Modifier
                            .align(alignment = Alignment.CenterHorizontally),
                        textAlign = TextAlign.Center,
                        minLines = 2,
                        style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Light)
                    )

                }
            }

        }
    }


}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "FavoritesTeam Empty (Light)", showBackground = true)
@Preview(
    name = "FavoritesTeam Empty (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun FavoritesTeamPreview() {
    FootballTheme {
        Surface {
            Box(modifier = Modifier.fillMaxSize()) {
                Error(
                    modifier = Modifier.align(Alignment.Center),
                    errorType = ErrorType.FOLLOWING
                )
            }
        }
    }
}