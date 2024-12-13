package com.football.common.extensions

fun Any?.toIntOrDefault() = (this as? Int) ?: -1
