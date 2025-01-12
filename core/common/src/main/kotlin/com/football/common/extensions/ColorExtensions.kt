package com.football.common.extensions

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

fun String?.toTableStatus():Pair<ImageVector,Color>?{
    return when(this){
        "up"-> Pair(Icons.Default.ArrowDropUp,Color(0xFF4CAF50))
        "down"-> Pair(Icons.Default.ArrowDropDown,Color(0xFF690005))
        else -> null
    }
}