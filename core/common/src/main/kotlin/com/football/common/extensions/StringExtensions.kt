package com.football.common.extensions

import androidx.compose.ui.graphics.Color
import com.google.gson.Gson

fun Any?.toStringOrEmpty() = this?.toString() ?: ""
fun Any?.toStringOrHypen() = this?.toString() ?: "-"


fun String.isNumericRegex() :Boolean {
    val regex = "-?\\d+(\\.\\d+)?".toRegex()
    return matches(regex)
}
fun Char.standingFormColor(): Color {
    return when(this){
        'W'-> Color(0xFF265A28)
        'L'-> Color(0xFF9C281F)
        else-> Color.Gray
    }
}
fun <A> String.fromJson(type: Class<A>): A {
    return Gson().fromJson(this, type)
}

fun <A> A.toJson(): String? {
    return Gson().toJson(this)
}

fun String?.defaultPersonColor()= this?:"ffffff"