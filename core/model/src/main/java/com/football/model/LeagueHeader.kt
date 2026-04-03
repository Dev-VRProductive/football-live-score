package com.football.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class LeagueHeader(
    val league: League?,
    val matchCount: Int,
    val isExpanded: Boolean = true
) : ListItem
