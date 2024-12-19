package com.football.score.player.ui.detail

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.ui.Error
import designsystem.icon.NiaIcons
import com.football.common.R
import com.football.model.PlayerProfile
import com.football.model.Teams
import com.football.network.BuildConfig
import com.football.score.database.model.Player
import com.football.score.player.ui.detail.tabItem.PlayerCareerScreen
import com.football.score.player.ui.detail.tabItem.PlayerMatchesScreen
import com.football.score.player.ui.detail.tabItem.PlayerProfileScreen
import com.football.score.player.ui.detail.tabItem.PlayerStatsScreen
import com.football.score.player.ui.detail.tabItem.PlayerTransferScreen
import com.football.ui.FollowingBtn
import designsystem.component.NiaScrollableTabRow
import designsystem.component.SmallSpace

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerDetailScreen(
    modifier: Modifier = Modifier,
    playerId: String = "",
    teamName: String = "",
    onBack: (() -> Unit)? = null,
    onPlayerClick: ((String, String) -> Unit),
    onFixtureClick: (String) -> Unit,
    onLeagueClick: (String) -> Unit,
    viewModel: PlayerDetailViewModel = hiltViewModel()
) {

    var response by remember {
        mutableStateOf<PlayerProfile.Response?>(PlayerProfile.Response())
    }
    viewModel.checkPlayerFollowing(if (BuildConfig.FLAVOR=="demo") "276" else playerId)
    val isFollowing by viewModel.isPlayerFollowing.collectAsStateWithLifecycle(initialValue = false)
    Column {
        CenterAlignedTopAppBar(
            title = { },
            navigationIcon = {
                IconButton(onClick = {
                    onBack?.invoke()
                }) {
                    Icon(
                        imageVector = NiaIcons.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            },
            actions = {
                Row {

                    FollowingBtn(onFollowClick = {
                        if (it) {
                            response?.player?.let { viewModel.removePlayerToFollowing(it) }
                        } else {
                            response?.player?.let { viewModel.addPlayerToFollowing(it) }
                        }
                    }, isFollowing = isFollowing)
                    SmallSpace()
                }

            },
            modifier = modifier.testTag("niaTopAppBar"),
        )
        val fixtures by viewModel.getProfile(playerId.toInt())
            .collectAsState(initial = Result.Loading())
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            when (fixtures) {
                is Result.Error -> {
                    Error(modifier = Modifier.align(Alignment.Center))
                }

                is Result.Success -> {
                    val schedule = (fixtures as Result.Success).data
                    if ((schedule).response?.isEmpty() == true) {
                        Error()

                    } else {
                        response=(fixtures as Result.Success).data.response?.first()
                        PlayerHeader(
                            teamItem =response ,
                            teamName = teamName,
                            onFixtureClick = onFixtureClick,
                            onPlayerClick = onPlayerClick,
                            onLeagueClick = onLeagueClick
                        )
                    }
                    //}
                }

                is Result.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
            }
        }
    }
}

@Composable
fun PlayerHeader(
    modifier: Modifier = Modifier,
    teamName: String,
    teamItem: PlayerProfile.Response?,
    onFixtureClick: (String) -> Unit,
    onLeagueClick: (String) -> Unit,
    onPlayerClick: (String, String) -> Unit
) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically, modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(bottom = 10.dp, top = 10.dp, start = 20.dp)
                .wrapContentHeight()
        ) {
            teamItem?.player?.apply {

                AsyncImage(
                    model = teamItem?.player?.photo.toStringOrEmpty(),
                    contentDescription = "Away",
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .align(Alignment.CenterVertically)
                )
                Spacer(modifier = Modifier.size(15.dp))
                Column(modifier = (Modifier.weight(0.5f))) {
                    Text(
                        text = name.toStringOrEmpty(),
                        textAlign = TextAlign.Center,
                        fontSize = 22.sp
                    )
                    Spacer(modifier = Modifier.size(5.dp))
                    Text(
                        text = teamName.toStringOrEmpty(),
                        textAlign = TextAlign.Center, modifier = Modifier
                            .padding(2.dp)
                            .background(
                                Color.Gray,
                                RoundedCornerShape(2.dp)
                            ),
                        style = TextStyle(fontSize = 13.sp, color = Color.White)
                    )
                    Spacer(modifier = Modifier.size(5.dp))

                }
            }


        }

        var tabIndex by remember { mutableIntStateOf(0) }
        val tabs = listOf(
            stringResource(id = R.string.profile),
            stringResource(id = R.string.matches),
            stringResource(id = R.string.stats),
            stringResource(id = R.string.career),
            stringResource(id = R.string.transfers),
        )
        val pagerState = rememberPagerState {
            tabs.size
        }
        LaunchedEffect(tabIndex) {
            pagerState.animateScrollToPage(tabIndex)
        }
        LaunchedEffect(key1 = pagerState.currentPage) {
            tabIndex = pagerState.currentPage
        }
        Column(modifier = Modifier.fillMaxWidth()) {
            NiaScrollableTabRow(selectedTabIndex = tabIndex) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        text = { Text(title, fontSize = 14.sp) },
                        selected = tabIndex == index,
                        onClick = { tabIndex = index },

                        )
                }
            }
            HorizontalPager(
                state = pagerState, modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { index ->
                when (index) {
                    0 -> PlayerProfileScreen(teamId = teamItem?.player?.id ?: -1)
                    1 -> PlayerMatchesScreen(
                        teamId = teamItem?.player?.id ?: -1,
                        onFixtureClick = onFixtureClick,
                        onLeagueClick = onLeagueClick
                    )

                    2 -> PlayerStatsScreen(teamId = teamItem?.player?.id ?: -1)
                    3 -> PlayerCareerScreen(teamId = teamItem?.player?.id ?: -1)
                    4 -> PlayerTransferScreen(
                        teamId = teamItem?.player?.id ?: -1,
                        onPlayerClick = onPlayerClick
                    )

                }
            }

        }
    }
}


