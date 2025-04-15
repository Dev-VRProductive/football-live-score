package com.football.common.extensions

fun Any?.toIntOrDefault(): Int {
    return when (this) {
        is Int -> this
        is String -> this.toIntOrNull() ?: -1
        else -> -1
    }

}

fun Any?.toIntOrZero() = (this as? Int) ?: 0

fun Long?.defaultColor() = this ?: 0xFF4CAF50
