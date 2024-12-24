package com.football.score.league

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.League
import com.football.model.Leagues
import com.football.ui.Error
import designsystem.component.CommonPullToRefresh
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch


@Composable
fun LeagueScreen(modifier: Modifier = Modifier, onLeagueClick:(League)->Unit, leagueViewModel: LeagueViewModel =  hiltViewModel()) {

    var isRefreshing by remember { mutableStateOf(false) }

    var leaguesResult by remember { mutableStateOf<Result<Leagues>>(Result.Loading()) }
    val coroutineScope = rememberCoroutineScope()
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            leagueViewModel.getLeagues().collectLatest {
                leaguesResult = it
                delay(1000)
                isRefreshing = false
            }
        }
    }
    LaunchedEffect(Unit) {
        leagueViewModel.getLeagues().collectLatest {
            leaguesResult = it
        }
    }

    CommonPullToRefresh(
        isRefreshing,
        onRefresh,
    ) {
        when (leaguesResult) {
            is Result.Error -> {
                Error()
            }

            is Result.Success -> {
                val schedule = (leaguesResult as Result.Success).data.response
                if (schedule?.isEmpty() == true) {
                    Error()
                } else {
                    LeaguesItems(leagues = schedule, onLeagueClick = onLeagueClick)
                }
            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }
        }
    }


}

@Composable
fun LeaguesItems(modifier: Modifier = Modifier, leagues: List<Leagues.Response?>?,onLeagueClick: (League) -> Unit) {
    leagues?.let {

        LazyColumn (Modifier.fillMaxSize()){
            items(leagues) { fixture ->
                fixture?.let {

                    LeagueItem(fixture = fixture,onLeagueClick = onLeagueClick)
                }
            }
        }
    }
}
@Composable
fun LeagueItem(modifier: Modifier = Modifier, fixture: Leagues.Response,onLeagueClick: (League) -> Unit) {
    Card(onClick = { fixture.league?.let { onLeagueClick.invoke(it) } }, modifier = Modifier.padding(10.dp)) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)){
                Spacer(modifier = Modifier.size(20.dp))
                AsyncImage(model =  fixture.league?.logo.toStringOrEmpty(),modifier=Modifier.size(30.dp), contentDescription = "League" )
                Spacer(modifier = Modifier.size(10.dp))
                Text(text = "${fixture.country?.name.toStringOrEmpty()} - ${fixture.league?.name.toStringOrEmpty()}")
            }

        }
    }

}