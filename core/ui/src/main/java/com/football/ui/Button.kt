package com.football.ui

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.twotone.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.football.common.R

@DevicePreviews
@Composable
fun FavUnFavBtn(modifier: Modifier = Modifier, onFollowClick: (Boolean) -> Unit={}, isFollowing: Boolean=false) {
        if (isFollowing){
            FavButton(modifier,onFollowClick)
        }else{
            UnFavButton(modifier,onFollowClick)
        }
}

@DevicePreviews
@Composable
fun FavButton(modifier: Modifier = Modifier, onFollowClick: (Boolean) -> Unit={}) {
    Icon(modifier=modifier.clickable{
        onFollowClick(false)
    },imageVector = Icons.Filled.Star, tint = MaterialTheme.colorScheme.primaryContainer, contentDescription = "Favorite")

}
@DevicePreviews
@Composable
fun UnFavButton(modifier: Modifier = Modifier, onFollowClick: (Boolean) -> Unit={}) {
    Icon(modifier=modifier.clickable{
        onFollowClick(true)
    },imageVector = Icons.TwoTone.Star, contentDescription = "UnFavorite")

}

@DevicePreviews
@Composable
fun NextGreenButton(modifier: Modifier=Modifier,onNext: () -> Unit={}){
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