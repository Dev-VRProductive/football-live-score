package com.football.score.league

import android.util.Log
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.League
import com.football.model.Leagues
import com.football.ui.Error
import com.football.ui.ErrorType


@Composable
fun LeagueScreen(
    modifier: Modifier = Modifier,
    onLeagueClick: (League) -> Unit,
    leagueViewModel: LeagueViewModel = hiltViewModel()
) {

    val leaguesResult = leagueViewModel.leagues.collectAsStateWithLifecycle(Result.Loading())
    Box(
        modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center,
    ) {
        when(leaguesResult.value){
            is Result.Error -> {
                Error(errorType = ErrorType.NoResult)
            }
            is Result.Loading->{
                CircularProgressIndicator()
            }

            is Result.Success -> {
                val items= (leaguesResult.value as Result.Success<List<Leagues.Response?>>).data
                Log.e("LeagueScreen: ",items.size.toString() )
                if (items.isEmpty()) {
                    Error(errorType = ErrorType.NoResult)
                } else {
                    LeaguesItems(leagues = items, onLeagueClick = onLeagueClick)
                }
            }
        }

    }


}

@Composable
fun LeaguesItems(
    modifier: Modifier = Modifier,
    leagues: List<Leagues.Response?>,
    onLeagueClick: (League) -> Unit
) {
    LazyColumn(Modifier.fillMaxSize()) {
        items(leagues) { fixture ->
            fixture?.let {

                LeagueItem(leagueItem = fixture, onLeagueClick = onLeagueClick)
            }
        }
    }
}

@Composable
fun LeagueItem(
    modifier: Modifier = Modifier,
    leagueItem: Leagues.Response?,
    onLeagueClick: (League) -> Unit
) {
    Card(
        onClick = { leagueItem?.league?.let { onLeagueClick.invoke(it) } },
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
                    model = leagueItem?.league?.logo.toStringOrEmpty(),
                    modifier = Modifier.size(30.dp),
                    contentDescription = "League"
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text(text = "${leagueItem?.country?.name.toStringOrEmpty()} - ${leagueItem?.league?.name.toStringOrEmpty()}")
            }

        }
    }

}