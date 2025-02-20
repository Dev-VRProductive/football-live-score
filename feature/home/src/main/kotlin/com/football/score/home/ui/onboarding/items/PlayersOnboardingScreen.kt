package com.football.score.home.ui.onboarding.items

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.football.common.extensions.toIntOrDefault
import com.football.common.extensions.toStringOrEmpty
import com.football.model.Player
import com.football.score.home.ui.onboarding.OnboardingViewModel
import com.football.ui.Error
import com.football.ui.ErrorType
import com.football.ui.FavUnFavBtn
import designsystem.component.FootImage
import designsystem.component.MinSpace
import designsystem.component.ShimmerLoading
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OnboardingPlayerScreen(
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    var followingLeagues by remember { mutableStateOf(emptyList<Int>()) }

    LaunchedEffect(viewModel) {
        viewModel.followingTeams().collectLatest { teams ->
            followingLeagues = teams.map { it.id.toIntOrDefault() }
        }
    }

    val lazyPagingItems = viewModel.getPlayersForTeams(followingLeagues).collectAsLazyPagingItems()

    if (followingLeagues.isEmpty()) {
        FullScreenError(ErrorType.PLAYER) // Show full-screen error if no leagues followed
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(5.dp)
    ) {
        LazyColumn(Modifier.fillMaxSize()) {
            items(lazyPagingItems.itemCount) { index ->
                lazyPagingItems[index]?.players?.forEach { player ->
                    PlayerItem(playerItem = player)
                }
            }

            when (lazyPagingItems.loadState.append) {
                is LoadState.Loading -> item {
                    ShimmerLoading(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .padding(5.dp)
                    )
                }

                is LoadState.Error, is LoadState.NotLoading -> {
                    if (lazyPagingItems.itemCount == 0) {
                        item { FullScreenError(ErrorType.PLAYER) }
                    }
                }
            }
        }
    }
}

@Composable
fun FullScreenError(errorType: ErrorType) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Error(errorType = errorType)
    }
}


@Composable
fun PlayerItem(
    modifier: Modifier = Modifier,
    playerItem: Player?,
    onboardingViewModel: OnboardingViewModel = hiltViewModel()
) {
    val favorite by onboardingViewModel.favoritePlayers.collectAsState()

    // Ensure `isFollowing` updates reactively when `favoriteLeagues` changes
    val isFollowing = remember(favorite, playerItem?.id) {
        playerItem?.id?.let { favorite.contains(it.toStringOrEmpty()) } == true
    }

    LaunchedEffect(playerItem?.id) {
        playerItem?.id?.let { onboardingViewModel.checkPlayerFavorite(it.toStringOrEmpty()) }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,

        modifier = Modifier
            .padding(5.dp)
            .fillMaxWidth()
    ) {
        MinSpace()
        FootImage(
            url = playerItem?.photo.toStringOrEmpty(),
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape),
            contentDescription = "League"
        )
        Spacer(modifier = Modifier.size(10.dp))
        Text(
            text = playerItem?.name.toStringOrEmpty(), modifier = Modifier.weight(0.6f)
        )
        Spacer(modifier = Modifier.size(10.dp))

        FavUnFavBtn(
            onFollowClick = {
                if (it) {
                    playerItem?.let {
                        onboardingViewModel.addPlayerToFollowing(playerItem)
                    }
                } else {
                    playerItem?.let {
                        onboardingViewModel.removePlayerFromFollowing(playerItem)
                    }
                }
            }, modifier = Modifier.align(Alignment.CenterVertically), isFollowing = isFollowing
        )

    }


}