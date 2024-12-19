package com.football.domain.domain

import com.football.common.extensions.toLeague
import com.football.common.extensions.toPlayer
import com.football.common.extensions.toTeams
import com.football.data.repository.following.FollowingRepository
import com.football.model.Leagues
import com.football.model.PlayerProfile
import com.football.model.Teams
import javax.inject.Inject

class FollowingUseCase @Inject constructor(private val followingRepository: FollowingRepository) {
    suspend fun addLeagueToFollowing(team: Leagues.Response.League) = followingRepository.addLeagueToFollowing(team.toLeague())
    suspend fun removeLeagueToFollowing(team: Leagues.Response.League) = followingRepository.removeLeagueToFollowing(team.toLeague())
    suspend fun isLeagueFollowing(teamId: String)= followingRepository.isLeagueFollowing(teamId)

    suspend fun addPlayerToFollowing(team: PlayerProfile.Response.Player) = followingRepository.addPlayerToFollowing(team.toPlayer())
    suspend fun removePlayerToFollowing(team: PlayerProfile.Response.Player) = followingRepository.removePlayerToFollowing(team.toPlayer())
    suspend fun isPlayerFollowing(teamId: String)= followingRepository.isPlayerFollowing(teamId)

    suspend fun addTeamToFollowing(team: Teams.Response.Team) = followingRepository.addTeamToFollowing(team.toTeams())
    suspend fun removeTeamToFollowing(team: Teams.Response.Team) = followingRepository.removeTeamToFollowing(team.toTeams())
    suspend fun isTeamFollowing(teamId: String)= followingRepository.isTeamFollowing(teamId)

    suspend fun getAllLeagues()= followingRepository.getAllLeagues()
    suspend fun getAllTeams()= followingRepository.getAllTeams()
    suspend fun getAllPlayers()= followingRepository.getAllPlayers()
}