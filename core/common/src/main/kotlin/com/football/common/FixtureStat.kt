package com.football.common


fun sumIfExist(map: Map<String, Int>, key: String, value: Int): Int {
    return map.getOrElse(key) { 0 } + value
}