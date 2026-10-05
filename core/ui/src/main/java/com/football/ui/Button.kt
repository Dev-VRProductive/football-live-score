package com.football.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.twotone.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.football.common.R

@DevicePreviews
@Composable
fun FavUnFavBtn(
    modifier: Modifier = Modifier,
    onFollowClick: (Boolean) -> Unit = {},
    isFollowing: Boolean = false,
    containerColor: Color = Color.Transparent,
    unfollowedTint: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
    iconSize: Dp = 30.dp,
) {
    val scale = remember { Animatable(1f) }

    LaunchedEffect(isFollowing) {
        if (isFollowing) {
            scale.snapTo(0.7f)
            scale.animateTo(
                targetValue = 1.35f,
                animationSpec = tween(120)
            )
            scale.animateTo(
                targetValue = 1f,
                animationSpec = androidx.compose.animation.core.spring(
                    dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
                    stiffness = androidx.compose.animation.core.Spring.StiffnessLow
                )
            )
        } else {
            scale.snapTo(1.2f)
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(150)
            )
        }
    }

    val iconColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isFollowing) MaterialTheme.colorScheme.primaryContainer else unfollowedTint,
        animationSpec = tween(200),
        label = "fav_color"
    )

    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(containerColor)
            .clickable(
                onClick = {
                    onFollowClick(!isFollowing)
                },
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = Modifier
                .size(iconSize)
                .scale(scale.value),
            imageVector = if (isFollowing) Icons.Filled.Star else Icons.TwoTone.Star,
            tint = iconColor,
            contentDescription = if (isFollowing) "Favorite" else "Unfavorite"
        )
    }
}

/** The star on detail-screen headers: on a light grey circle so it stands out on any header colour. */
@Composable
fun HeaderFavUnFavBtn(
    isFollowing: Boolean,
    onFollowClick: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    FavUnFavBtn(
        modifier = modifier.minimumInteractiveComponentSize(),
        onFollowClick = onFollowClick,
        isFollowing = isFollowing,
        containerColor = Color(0xFFE8E8E8),
        unfollowedTint = Color(0xFF5F6368),
        iconSize = 24.dp,
    )
}

@Composable
fun FavBtn(modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Icon(
        modifier = modifier
            .size(30.dp)
            .clip(CircleShape)
            .clickable {
                onClick.invoke()
            },
        imageVector = Icons.Filled.Star,
        tint = MaterialTheme.colorScheme.primaryContainer,
        contentDescription = "UnFavorite"
    )
}

@DevicePreviews
@Composable
fun NextGreenButton(modifier: Modifier = Modifier, onNext: () -> Unit = {}) {
    Button(
        onClick = onNext,
        modifier = modifier,
        colors = ButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = Color.White,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = Color.Black
        )
    ) { Text(stringResource(R.string.next)) }
}

@DevicePreviews
@Composable
fun LetsGoGreenButton(modifier: Modifier = Modifier, onNext: () -> Unit = {}) {
    Button(
        onClick = onNext,
        modifier = modifier,
        colors = ButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = Color.White,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = Color.Black
        )
    ) { Text(stringResource(R.string.let_go)) }
}