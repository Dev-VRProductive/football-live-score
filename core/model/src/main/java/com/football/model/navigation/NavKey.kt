package com.football.model.navigation

import kotlinx.serialization.Serializable

/**
 * Marker interface for state-driven Navigation 3 keys across FootKick.
 *
 * Implements Google's Navigation 3 type-safe state contract, replacing string-based
 * route paths and opaque NavController arguments with compile-time checked,
 * serializable destination keys.
 */
interface NavKey

/**
 * State-driven destination keys for Navigation 3.
 */
@Serializable
sealed interface Screen : NavKey {
    @Serializable
    data object FixturesList : Screen

    @Serializable
    data class MatchDetails(val fixtureId: String) : Screen

    @Serializable
    data class TeamDetails(val teamId: String, val teamName: String? = null) : Screen

    @Serializable
    data class LeagueDetails(val leagueId: String, val leagueName: String? = null) : Screen

    @Serializable
    data class PlayerDetails(val playerId: String, val playerName: String? = null) : Screen
}
