package com.football.model

import kotlinx.serialization.Serializable

@Serializable
data class LeagueHeader(
    val league: League?,
    val matchCount: Int,
    val isExpanded: Boolean = true
) : ListItem
