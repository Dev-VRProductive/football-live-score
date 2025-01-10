package com.football.ui

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.football.common.R
@DevicePreviews
@Composable
fun FollowingBtn(modifier: Modifier = Modifier,onFollowClick: (Boolean) -> Unit={},isFollowing: Boolean=false) {
        if (isFollowing){
            FollowingButton(modifier,onFollowClick)
        }else{
            UnFollowingButton(modifier,onFollowClick)
        }
}

@DevicePreviews
@Composable
fun FollowingButton(modifier: Modifier = Modifier,onFollowClick: (Boolean) -> Unit={}) {

     Button(onClick = { onFollowClick.invoke(true)}, colors = ButtonColors(containerColor = Color.White, contentColor = Color.Black, disabledContainerColor = Color.Transparent, disabledContentColor = Color.Transparent)) {
         Text(text = stringResource(id = R.string.following))
     }
}
@DevicePreviews
@Composable
fun UnFollowingButton(modifier: Modifier = Modifier,onFollowClick: (Boolean) -> Unit={}) {

     OutlinedButton(onClick = { onFollowClick.invoke(false)}, colors = ButtonColors(containerColor = Color.Transparent, contentColor = Color.White, disabledContainerColor = Color.Transparent, disabledContentColor = Color.Transparent)) {
         Text(text = stringResource(id = R.string.follow))
     }
}

@DevicePreviews
@Composable
fun FollowingThemeButton(modifier: Modifier = Modifier,onFollowClick: (Boolean) -> Unit={}) {

    Button(onClick = { onFollowClick.invoke(true)}, colors = ButtonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary, disabledContainerColor = Color.Transparent, disabledContentColor = Color.Transparent)) {
        Text(text = stringResource(id = R.string.following))
    }
}

@DevicePreviews
@Composable
fun UnFollowingThemeButton(modifier: Modifier = Modifier,onFollowClick: (Boolean) -> Unit={}) {

     OutlinedButton(onClick = { onFollowClick.invoke(false)}, colors = ButtonColors(containerColor = Color.Transparent, contentColor = MaterialTheme.colorScheme.primary, disabledContainerColor = Color.Transparent, disabledContentColor = Color.Transparent)) {
         Text(text = stringResource(id = R.string.follow))
     }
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