package com.football.common.extensions

import androidx.compose.ui.graphics.Color

fun String?.toTableStatus():Color{
    return when(this){
        "up"-> Color(0xFF4CAF50)
        "down"-> Color(0xFF690005)
        else -> {Color.Transparent}
    }
}