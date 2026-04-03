package com.football.model

import kotlinx.serialization.Serializable

@Serializable
data class PollVoteRequest(
    val fixtureId: Int,
    val vote: String,
    val deviceId: String,
    val deviceModel: String? = null,
    val deviceBrand: String? = null,
    val location: String? = null
)

@Serializable
data class PollStats(
    val home: Int = 0,
    val draw: Int = 0,
    val away: Int = 0,
    val total: Int = 0
)
