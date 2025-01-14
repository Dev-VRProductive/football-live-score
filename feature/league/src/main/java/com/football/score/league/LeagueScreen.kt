package com.football.score.league

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import coil.size.Size
import com.football.common.extensions.toLeague
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.AdItem
import com.football.model.CountryLeagues
import com.football.model.League
import com.football.model.ListItem
import com.football.score.ads.ui.AdmobAdaptiveInline
import com.football.ui.Error
import com.football.ui.ErrorType
import com.football.ui.FavButton
import com.football.ui.UnFavButton
import designsystem.component.BaseLayout
import designsystem.component.MinSpace
import kotlinx.coroutines.flow.collectLatest

@Composable
internal fun LeagueScreen(
    modifier: Modifier = Modifier,
    onLeagueClick: (League) -> Unit,
    leagueViewModel: LeagueViewModel = hiltViewModel()
    ) {
    val leaguesResult = leagueViewModel.leaguesByCountry.collectAsStateWithLifecycle(Result.Loading())
    BaseLayout {
        when (leaguesResult.value) {
            is Result.Error -> {
                Error(errorType = ErrorType.NoResult)
            }

            is Result.Loading -> {
                CircularProgressIndicator()
            }

            is Result.Success -> {
                val items = (leaguesResult.value as Result.Success<List<ListItem>>).data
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
    leagues: List<ListItem>,
    onLeagueClick: (League) -> Unit,
    leagueViewModel: LeagueViewModel = hiltViewModel()
) {
    var followingLeagues by remember {
        mutableStateOf<List<com.football.score.database.model.League>>(
            emptyList()
        )
    }
    LaunchedEffect(Unit) {
        leagueViewModel.followingLeagues().collectLatest {
            followingLeagues = it
        }
    }
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            FollowingLeaguesHeader(followingLeagues, onLeagueClick)
        }

        items(leagues) { fixture ->
            when (fixture) {
                is CountryLeagues -> {
                    CountryLeagues(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp), countryLeagues = fixture, onLeagueClick = onLeagueClick
                    )
                }


                is AdItem -> {
                    AdmobAdaptiveInline()
                }
            }
        }
    }
}


@Composable
fun FollowingLeaguesHeader(
    leagues: List<com.football.score.database.model.League> = arrayListOf(),
    onLeagueClick: (League) -> Unit
) {
    if (leagues.isNotEmpty()) {
        Card(modifier = Modifier.padding(10.dp)) {
            Column(Modifier.padding(5.dp)) {
                Text(
                    stringResource(com.football.common.R.string.following),
                    modifier = Modifier.padding(5.dp)
                )
                leagues.forEach {
                    LeagueItem(
                        modifier = Modifier
                            .padding(5.dp),
                        leagueItem = it.toLeague(),
                        onLeagueClick = onLeagueClick,
                        isCountryWise = true
                    )
                }
            }


        }
    }
}

@Composable
fun CountryLeagues(
    modifier: Modifier = Modifier, countryLeagues: CountryLeagues, onLeagueClick: (League) -> Unit
) {
    var canShowFixtures by remember {
        mutableStateOf(false)
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp)
    ) {
        Column(Modifier.clickable {
            canShowFixtures = !canShowFixtures

        }) {
            Box(Modifier.padding(4.dp)) {

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxWidth()
                ) {
                    val painter = rememberAsyncImagePainter(
                        model = ImageRequest.Builder(LocalContext.current)
                            .decoderFactory(SvgDecoder.Factory())
                            .data(countryLeagues.country?.flag.toStringOrEmpty())
                            .error(com.football.common.R.drawable.ic_league_default)
                            .placeholder(com.football.common.R.drawable.ic_league_default)
                            .size(Size.ORIGINAL) // Set the target size to load the image at.
                            .build()
                    )
                    Image(
                        painter = painter,
                        contentDescription = "Flag",
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.size(10.dp))
                    Text(
                        text = countryLeagues.country?.name.toStringOrEmpty(),
                        style = TextStyle(fontWeight = FontWeight.Bold),
                        fontSize = 18.sp
                    )

                }
                Row(
                    Modifier.align(Alignment.CenterEnd)
                ) {

                    if (!canShowFixtures) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .defaultMinSize(20.dp) // Set the size of the circle
                                .clip(CircleShape) // Clip the box into a circular shape
                                .background(Color.Gray)
                                .align(Alignment.CenterVertically)// Set the background color
                        ) {
                            Text(
                                text = countryLeagues.response?.size.toStringOrEmpty(),
                                color = Color.White, // Text color
                                style = MaterialTheme.typography.titleSmall // Text style
                                ,
                                modifier = Modifier.padding(start = 5.dp, end = 5.dp)
                            )
                        }
                    }

                    Icon(
                        imageVector = if (canShowFixtures) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                        contentDescription = "League",
                        modifier = Modifier
                            .size(35.dp)
                            .padding(4.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            VerticalDivider(thickness = 1.dp)
            if (canShowFixtures) {
                countryLeagues.response?.forEach { fixtureItem ->
                    LeagueItem(
                        modifier = Modifier
                            .padding(top = 5.dp, end = 5.dp, bottom = 5.dp),
                        leagueItem = fixtureItem?.league,
                        onLeagueClick = onLeagueClick,
                        isCountryWise = true
                    )
                }
            }
        }
    }
}

@Composable
fun LeagueItem(
    modifier: Modifier = Modifier,
    leagueItem: League?,
    onLeagueClick: (League) -> Unit,
    isCountryWise: Boolean,
    leagueViewModel: LeagueViewModel= hiltViewModel()
) {

    var isFollowing by remember { mutableStateOf(false) }
    LaunchedEffect(leagueItem?.id) {
        leagueViewModel.checkLeagueFavorite(leagueItem?.id.toStringOrEmpty()).collectLatest {
            if (it!=null && it.leagueId!=null){
                isFollowing=true
            }else{
                isFollowing=false
            }
        }

    }



    Column(
        modifier = modifier
            .clickable {
                leagueItem?.let { onLeagueClick.invoke(it) }
            }) {
        Row(
            verticalAlignment = Alignment.CenterVertically,

            modifier = Modifier
                .padding(5.dp)
                .fillMaxWidth()
        ) {
            MinSpace()
            AsyncImage(
                model = leagueItem?.logo.toStringOrEmpty(),
                modifier = Modifier.size(30.dp),
                contentDescription = "League"
            )
            Spacer(modifier = Modifier.size(10.dp))
            Text(modifier = Modifier.weight(0.8f),text = if (isCountryWise) leagueItem?.name.toStringOrEmpty() else "${leagueItem?.country.toStringOrEmpty()} - ${leagueItem?.name.toStringOrEmpty()}")

            leagueItem?.apply {
                if (!isFollowing) {
                    UnFavButton(onFollowClick = {
                        leagueViewModel.addLeagueToFollowing(this)
                        isFollowing=true
                    }, modifier = Modifier.align(Alignment.CenterVertically))
                } else {
                    FavButton(onFollowClick = {
                        leagueViewModel.removeLeagueToFollowing(this)
                        isFollowing=false
                    }, modifier = Modifier.align(Alignment.CenterVertically))
                }
            }

        }

    }


}

