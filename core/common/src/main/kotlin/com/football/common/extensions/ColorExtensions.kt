package com.football.common.extensions

import androidx.compose.ui.graphics.Color

fun String?.toTableStatus():Color{
    return when(this){
        "up"-> Color.Green
        "down"-> Color.Red
        else -> {Color.Transparent}
    }
}