package com.football.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FavoritesBootstrapResponse(
    @SerialName("country") val country: String = "",
    @SerialName("countryName") val countryName: String = "",
    @SerialName("isDetected") val isDetected: Boolean = false,
    @SerialName("leagues") val leagues: List<BootstrapLeague> = emptyList(),
    @SerialName("teams") val teams: List<BootstrapTeam> = emptyList(),
    @SerialName("defaultFavoriteLeagueIds") val defaultFavoriteLeagueIds: List<Int> = emptyList(),
    @SerialName("defaultFavoriteTeamIds") val defaultFavoriteTeamIds: List<Int> = emptyList(),
    @SerialName("generatedAt") val generatedAt: String? = null
)

@Serializable
data class BootstrapLeague(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("logo") val logo: String? = null,
    @SerialName("tier") val tier: String? = "local",
    @SerialName("priority") val priority: Int = 0,
    @SerialName("isDefaultFavorite") val isDefaultFavorite: Boolean = false
) {
    fun toLeague(countryName: String? = null): League = League(
        id = id,
        name = name,
        logo = logo.orEmpty(),
        country = countryName.orEmpty()
    )
}

@Serializable
data class BootstrapTeam(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("code") val code: String? = null,
    @SerialName("logo") val logo: String? = null,
    @SerialName("leagueId") val leagueId: Int? = null,
    @SerialName("tier") val tier: String? = "local",
    @SerialName("priority") val priority: Int = 0,
    @SerialName("isDefaultFavorite") val isDefaultFavorite: Boolean = false
) {
    fun toTeam(countryName: String? = null): Team = Team(
        id = id,
        name = name,
        code = code.orEmpty(),
        logo = logo.orEmpty(),
        country = countryName.orEmpty(),
        national = true
    )
}
