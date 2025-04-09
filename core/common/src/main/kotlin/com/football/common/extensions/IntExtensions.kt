package com.football.common.extensions

fun Any?.toIntOrDefault() = (this as? Int) ?: -1
fun Any?.toIntOrZero() = (this as? Int) ?: 0

fun Long?.defaultColor() = this ?: 0xFF4CAF50
