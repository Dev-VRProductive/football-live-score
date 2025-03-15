package com.football.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.football.common.R

@DevicePreviews
@Composable
fun FavUnFavBtn(
    modifier: Modifier = Modifier,
    onFollowClick: (Boolean) -> Unit = {},
    isFollowing: Boolean = false
) {
    var isFavorite by remember { mutableStateOf(isFollowing) }
    val scale = remember { Animatable(1f) }

    LaunchedEffect(isFavorite) {
        if (isFavorite) {
            scale.animateTo(1.3f, animationSpec = tween(150))
            scale.animateTo(1f, animationSpec = tween(150))
        }
    }
    Box(
        modifier = modifier
            .size(40.dp) // Set a fixed circular size
            .clip(CircleShape) // Make the touch area circular
            .clickable(
                onClick = {
                    isFavorite = !isFavorite
                    onFollowClick(isFavorite)
                },
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = Modifier
                .size(30.dp)
                .scale(scale.value),
            imageVector = if (isFavorite) Icons.Filled.Star else Icons.TwoTone.Star,
            tint = MaterialTheme.colorScheme.primaryContainer,
            contentDescription = if (isFavorite) "Favorite" else "Unfavorite"
        )
    }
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