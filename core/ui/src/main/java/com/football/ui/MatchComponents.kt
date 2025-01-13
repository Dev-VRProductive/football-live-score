package com.football.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ShortStatus(modifier: Modifier = Modifier, title: String) {
    if (title.lowercase() == "live") {
        LiveStatus(Modifier.size(15.dp))
    } else {

        Box(
            modifier = Modifier
                .defaultMinSize(30.dp, 30.dp)
                .clip(
                    CircleShape
                )
                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = title,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
            )

        }
    }
}

@Composable
fun LiveStatus(modifier: Modifier=Modifier){
    Image(
        painter = painterResource(com.football.common.R.drawable.live_label),
        modifier = modifier,
        contentScale = ContentScale.Crop,
        contentDescription = ""
    )
}