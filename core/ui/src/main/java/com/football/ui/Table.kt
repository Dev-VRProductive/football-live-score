package com.football.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

@Composable
fun HeaderItem(modifier: Modifier = Modifier.padding(5.dp), title: String) {
    Text(text = title, modifier = modifier, style = TextStyle())

}