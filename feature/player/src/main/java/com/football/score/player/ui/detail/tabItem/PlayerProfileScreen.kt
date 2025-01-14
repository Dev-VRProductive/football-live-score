package com.football.score.player.ui.detail.tabItem

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.analytics.AnalyticsEvent
import com.football.common.R
import com.football.common.extensions.toIntOrZero
import com.football.common.extensions.toStringOrEmpty
import com.football.common.extensions.toStringOrHypen
import com.football.model.PlayerStatistics
import com.football.score.player.ui.detail.PlayerDetailViewModel
import com.football.ui.Error
import designsystem.component.BaseLayout
import designsystem.component.MinSpace
import designsystem.component.SmallSpace
import designsystem.component.SmallTeamIcon
import designsystem.component.Space

@Composable
fun PlayerProfileScreen(
    modifier: Modifier = Modifier, viewModel: PlayerDetailViewModel = hiltViewModel()
) {
    val profileState = viewModel.profileState.collectAsStateWithLifecycle(initialValue = null)
    viewModel.logEvent(AnalyticsEvent.TabName.PROFILE)
    val info = profileState.value
    BaseLayout{
        if (info != null) {

            LazyColumn(Modifier.fillMaxSize()) {
                item {
                    PlayerBioData(info)
                }
                item {
                    PlayerPosition(info)
                }
            }
        } else {
            Box(Modifier.fillMaxSize()) {
                Error(modifier = Modifier.align(Alignment.Center))
            }
        }
    }

}

@Composable
fun PlayerPosition(data: PlayerStatistics.Response) {
    data.apply {

        Card(
            Modifier
                .fillMaxWidth()
                .padding(30.dp)
        ) {
            Row {
                Column(
                    Modifier
                        .weight(1f)
                        .padding(top = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = stringResource(id = R.string.position)
                    )
                    MinSpace()
                    Text(
                        text = statistics?.firstOrNull()?.games?.position.toStringOrHypen(),
                        style = MaterialTheme.typography.titleSmall
                    )


                }

                Column(
                    Modifier
                        .weight(1f)
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box {
                        Image(
                            painter = painterResource(id = R.drawable.football_ground_grey),
                            contentDescription = "",
                            modifier = Modifier.height(150.dp),
                            contentScale = ContentScale.Crop
                        )
                        val position = statistics?.firstOrNull()?.games?.position
                        Column(Modifier.align(Alignment.BottomCenter)) {
                            SmallSpace()
                            if (position != null) {
                                when (position.lowercase()) {
                                    "goalkeeper" -> {
                                        Position("GK")
                                    }

                                    "defender" -> {
                                        Position("D")
                                        Space()
                                    }

                                    "midfielder" -> {
                                        Position("DM")
                                        Space()
                                        Space()
                                    }

                                    "forward" -> {
                                        Position("F")
                                        Space()
                                        Space()
                                        Space()
                                    }

                                    "attacker" -> {
                                        Position("A")
                                        Space()
                                        Space()
                                        Space()
                                        Space()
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

@Composable
private fun Position(s: String) {
    Text(
        s, modifier = Modifier
            .clip(
                RoundedCornerShape(10.dp)
            )
            .background(MaterialTheme.colorScheme.surface)
            .padding(start = 5.dp, end = 5.dp, top = 2.dp, bottom = 2.dp), fontSize = 11.sp
    )
}

@Composable
private fun PlayerBioData(data: PlayerStatistics.Response) {
    data.apply {

        Card(Modifier.padding(10.dp)) {
            Column {
                Row(Modifier.padding(top = 10.dp, bottom = 10.dp)) {
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = player?.height.toStringOrHypen())
                        Text(text = stringResource(id = R.string.height))
                    }
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = player?.age.toStringOrHypen())
                        Text(text = player?.birth?.date.toStringOrHypen())
                    }
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = player?.nationality.toStringOrHypen())
                        Text(text = stringResource(id = R.string.country))
                    }
                }
                Row(Modifier.padding(top = 10.dp, bottom = 10.dp)) {
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = statistics?.firstOrNull()?.games?.number.toStringOrHypen())
                        Text(text = stringResource(id = R.string.shirt))
                    }
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = player?.weight.toStringOrHypen())
                        Text(text = stringResource(id = R.string.weight))
                    }
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = player?.birth?.place.toStringOrHypen())
                        Text(text = stringResource(id = R.string.birth_place))
                    }
                }
                HorizontalDivider()
                Row(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(10.dp)
                ) {
                    SmallTeamIcon(
                        modifier = Modifier.size(25.dp),
                        url = statistics?.firstOrNull()?.team?.logo.toStringOrEmpty()
                    )
                    Space()
                    Text(text = statistics?.firstOrNull()?.team?.name.toStringOrEmpty())
                    SmallSpace()
                    Text(text = statistics?.firstOrNull()?.league?.season.toStringOrEmpty())
                }
                Row(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(10.dp)
                ) {
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = statistics?.firstOrNull()?.games?.appearences.toStringOrHypen())
                        Text(text = stringResource(id = R.string.matches))
                    }
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "${statistics?.firstOrNull()?.penalty?.saved.toIntOrZero()}/${statistics?.firstOrNull()?.penalty?.won.toIntOrZero()}")
                        Text(text = stringResource(id = R.string.saved_penalties))
                    }
                }
            }
        }
    }
}