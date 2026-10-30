package com.football.score.home.ui.onboarding.items

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.model.Player
import com.football.model.SuggestedPlayers
import com.football.score.home.ui.onboarding.OnboardingViewModel
import com.football.ui.Error
import com.football.ui.ErrorType
import com.football.ui.FavUnFavBtn
import designsystem.component.BaseLayout
import designsystem.component.FootImage
import designsystem.component.MinSpace
import designsystem.component.ShimmerLoading

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OnboardingPlayerScreen(
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {

    val suggestedPlayers by viewModel.suggestedPlayers.collectAsStateWithLifecycle()
    val favoritePlayers by viewModel.favoritePlayers.collectAsStateWithLifecycle()

    BaseLayout {
        when (val result = suggestedPlayers) {
            is Result.Error -> {
                FullScreenError(errorType = ErrorType.NoTeamsFound)

            }

            is Result.Loading<*> -> {
                ShimmerLoading(
                    modifier = Modifier
                        .size(Dp.Infinity, 100.dp)
                        .padding(5.dp)
                )
            }

            is Result.Success -> {
                val items = result.data
                if (items.players.isEmpty()) {
                    FullScreenError(errorType = ErrorType.PLAYER)

                } else {
                    val sortedPlayers = remember(items.players, favoritePlayers) {
                        items.players.sortedWith(
                            compareByDescending { player ->
                                val id = player?.id?.toStringOrEmpty()
                                id != null && favoritePlayers.contains(id)
                            }
                        )
                    }
                    LazyColumn {
                        items(
                            sortedPlayers,
                            key = { player ->
                                player?.id ?: player.hashCode()
                            },
                            contentType = { "PlayerItem" }
                        ) { suggestedPlayer ->
                            val isFollowing = suggestedPlayer?.id?.let { favoritePlayers.contains(it.toStringOrEmpty()) } == true
                            PlayerItem(
                                playerItem = suggestedPlayer,
                                isFollowing = isFollowing,
                                onToggleFavorite = { p ->
                                    if (isFollowing) {
                                        viewModel.removePlayerFromFollowing(p)
                                    } else {
                                        viewModel.addPlayerToFollowing(p)
                                    }
                                }
                            )
                        }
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
            .padding(16.dp), contentAlignment = Alignment.Center
    ) {
        Error(errorType = errorType)
    }
}


@Composable
fun PlayerItem(
    modifier: Modifier = Modifier,
    playerItem: Player?,
    isFollowing: Boolean,
    onToggleFavorite: (Player) -> Unit,
) {
    val rowBackgroundColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isFollowing) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface,
        animationSpec = androidx.compose.animation.core.tween(250),
        label = "player_bg_anim"
    )

    val toggleFavorite: () -> Unit = {
        playerItem?.let { onToggleFavorite(it) }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(5.dp)
            .fillMaxWidth()
            .background(rowBackgroundColor)
            .clickable { toggleFavorite() }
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
            onFollowClick = { toggleFavorite() },
            modifier = Modifier.align(Alignment.CenterVertically),
            isFollowing = isFollowing
        )

    }
}