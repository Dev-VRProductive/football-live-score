package com.football.domain.repository

interface TopicRepository {
    fun subscribeToPlayer(playerId: String)
    fun unsubscribeFromPlayer(playerId: String)
    fun subscribeToTeam(teamId: String)
    fun unsubscribeFromTeam(teamId: String)
    fun subscribeToLeague(leagueId: String)
    fun unsubscribeFromLeague(leagueId: String)
    fun subscribeGeneralTopic()
}
