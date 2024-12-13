package com.football.model

import com.football.model.Fixtures.Response.League
import kotlinx.serialization.Serializable


@Serializable
data class LeagueResponse(
    val leagueFixtures: List<Fixtures.Response>? = listOf(),
    val league: League?,
):ListItem

@Serializable
data class LeagueDateResponse(
    val leagueFixtures: List<Fixtures.Response>? = listOf(),
    val date: String?,
):ListItem

@Serializable
data class FixturesByCountryResponse(
    val leagueFixtures: List<Fixtures.Response>? = listOf(),
    val league: League?,
):ListItem





