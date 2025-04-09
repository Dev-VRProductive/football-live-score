package com.football.model.navigation

data class MatchNav(
    val id: String = "",
    val team1Name: String?,
    val team1Logo: String?,
    val team2Name: String?,
    val team2Logo: String?
)

data class LeagueNav(
    val id: String?,
    val name: String?,
    val logo: String?

)

data class TeamNav(
    val id: String?,
    val name: String?,
    val logo: String?
)

data class PlayerNav(
    val id: String,
    val teamName: String = "",
    val name: String,
    val logo: String,
    val teamId: String = "",
    val colorCode: Long? = null
)