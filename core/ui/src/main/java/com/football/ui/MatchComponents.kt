package com.football.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ShortStatus(modifier: Modifier = Modifier, title: String) {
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
            fontSize = 8.sp,
            textAlign = TextAlign.Center,
        )
    }
}