package com.football.score.database.util

import androidx.room.TypeConverter
import com.football.score.database.model.AdMediator
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class MediatorsConverter {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromMediatorsList(value: List<AdMediator>?): String? {
        return value?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toMediatorsList(value: String?): List<AdMediator>? {
        return value?.let { json.decodeFromString(it) }
    }
}
