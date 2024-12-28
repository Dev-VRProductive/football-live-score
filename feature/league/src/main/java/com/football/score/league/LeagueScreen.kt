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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.football.common.extensions.toStringOrEmpty
import com.football.model.League
import com.football.model.Leagues
import com.football.ui.Error


@Composable
fun LeagueScreen(
    modifier: Modifier = Modifier,
    onLeagueClick: (League) -> Unit,
    leagueViewModel: LeagueViewModel = hiltViewModel()
) {

    val leaguesResult = leagueViewModel.leagues.collectAsStateWithLifecycle(null)
    leagueViewModel.fetchLeagues()
    Box(
        modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center,
    ) {
        val schedule = leaguesResult.value
        if (schedule?.isEmpty() == true) {
            Error()
        } else {
            LeaguesItems(leagues = schedule, onLeagueClick = onLeagueClick)
        }

    }


}

@Composable
fun LeaguesItems(
    modifier: Modifier = Modifier,
    leagues: List<Leagues.Response?>?,
    onLeagueClick: (League) -> Unit
) {
    leagues?.let {

        LazyColumn(Modifier.fillMaxSize()) {
            items(leagues) { fixture ->
                fixture?.let {

                    LeagueItem(fixture = fixture, onLeagueClick = onLeagueClick)
                }
            }
        }
    }
}

@Composable
fun LeagueItem(
    modifier: Modifier = Modifier,
    fixture: Leagues.Response,
    onLeagueClick: (League) -> Unit
) {
    Card(
        onClick = { fixture.league?.let { onLeagueClick.invoke(it) } },
        modifier = Modifier.padding(5.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically, modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Spacer(modifier = Modifier.size(20.dp))
                AsyncImage(
                    model = fixture.league?.logo.toStringOrEmpty(),
                    modifier = Modifier.size(30.dp),
                    contentDescription = "League"
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text(text = "${fixture.country?.name.toStringOrEmpty()} - ${fixture.league?.name.toStringOrEmpty()}")
            }

        }
    }

}