package com.football.score.favorites.ui

// ... (skipping some lines, actually I'll use multi_replace to be precise)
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
import com.football.model.League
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
                    contentType = { "league_grid_item" }
                ) { league ->
                    FollowingLeagueItem(
                        league = league,
                        onLeagueClick = onLeagueClick,
                        onRemove = { followingViewModel.removeLeagueToFollowing(league) }
                    )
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
    showFavOption: Boolean = false,
    onRemove: () -> Unit
) {
    F11Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        shape = RoundedCornerShape(8.dp),
    ) {
        league.apply {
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
                            onLeagueClick.invoke(
                                com.football.model.League(
                                    name = name,
                                    id = id,
                                    logo = logo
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

@Preview(name = "FavoritesLeague Empty (Light)", showBackground = true)
@Preview(
    name = "FavoritesLeague Empty (Dark)",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun FavoritesLeaguePreview() {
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