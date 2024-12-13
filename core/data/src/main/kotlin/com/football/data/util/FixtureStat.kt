package com.football.data.util

import java.util.HashMap


fun sumIfExist(map: Map<String, Int>, key: String, value: Int): Int {
    return map.getOrElse(key) { 0 } + value
}