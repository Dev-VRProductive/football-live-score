package com.football.score.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "match_polls")
data class MatchPoll(
    @PrimaryKey
    val fixtureId: Int,
    val vote: String, // "HOME", "DRAW", "AWAY", "SKIP"
    val timestamp: Long = System.currentTimeMillis()
)
