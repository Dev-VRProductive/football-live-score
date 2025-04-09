package com.football.common.extensions

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

fun String?.toTableStatus(): Pair<ImageVector, Color>? {
    return when (this) {
        "up" -> Pair(Icons.Default.ArrowDropUp, GreenColor)
        "down" -> Pair(Icons.Default.ArrowDropDown, RedColor)
        else -> null
    }
}


val RedColor = Color(0xFFD82617)
val GreenColor = Color(0xFF1DB954)
val DrawColor = Color(0xFFD9D9D9)