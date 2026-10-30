package com.football.domain.domain

import com.football.common.extensions.execute
import com.football.common.result.Result
import com.football.domain.repository.MatchRepository
import com.football.domain.repository.PlayerRepository
import com.football.domain.repository.TeamRepository
import com.football.model.FixtureQuery
import com.football.model.Fixtures
import com.football.model.Leagues
import com.football.model.ListItem
import com.football.model.Player
import com.football.model.PlayerQuery
import com.football.model.TeamQuery
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchUseCase @Inject constructor(
    private val leagueUseCase: LeagueUseCase,
    private val teamRepository: TeamRepository,
    private val playerRepository: PlayerRepository,
    private val matchRepository: MatchRepository
) {
    private var cachedLeagues: List<ListItem>? = null

    fun getSuggestedPlayers(): Flow<Result<List<Player>>> = flow {
        when (val result = playerRepository.getSuggestedPlayers()) {
            is Result.Success -> {
                val players = result.data.players.filterNotNull()
                emit(Result.Success(players))
            }
            is Result.Error -> emit(Result.Error(result.exception))
            is Result.Loading -> emit(Result.Loading())
        }
    }.execute()

    fun searchLeagues(query: String): Flow<Result<List<ListItem?>>> = flow {
        emit(Result.Loading())
        val leagues = cachedLeagues
        if (leagues != null) {
            val filtered = filterLeagues(leagues, query)
            emit(Result.Success(filtered))
        } else {
            leagueUseCase.getLeaguesData().collectLatest { result ->
                if (result is Result.Success) {
                    val allLeagues = result.data.second
                    cachedLeagues = allLeagues
                    val filtered = filterLeagues(allLeagues, query)
                    emit(Result.Success(filtered))
                } else if (result is Result.Error) {
                    emit(Result.Error(result.exception))
                }
            }
        }
    }.execute()

    private fun filterLeagues(leagues: List<ListItem>, query: String): List<ListItem?> {
        if (query.isBlank()) return leagues
        return leagues.filter { item ->
            item is Leagues.Response && (
                item.league?.name?.contains(query, ignoreCase = true) == true ||
                item.country?.name?.contains(query, ignoreCase = true) == true
            )
        }
    }

    fun searchTeams(query: String): Flow<Result<List<ListItem?>>> = flow {
        if (query.length > 3) {
            emit(Result.Loading())
            try {
                val teams = teamRepository.getTeams(TeamQuery(search = query))
                val response = teams.response
                if (response.isEmpty()) {
                    emit(Result.Error(Exception("No Data found")))
                } else {
                    emit(Result.Success(response))
                }
            } catch (e: Exception) {
                emit(Result.Error(e))
            }
        } else {
            emit(Result.Success(emptyList()))
        }
    }.execute()

    fun searchPlayers(query: String): Flow<Result<List<ListItem?>>> = flow {
        if (query.length > 3) {
            emit(Result.Loading())
            try {
                val profile = playerRepository.getPlayersProfile(PlayerQuery(search = query))
                val response = profile.response
                if (response.isNullOrEmpty()) {
                    emit(Result.Error(Exception("No Data found")))
                } else {
                    emit(Result.Success(response))
                }
            } catch (e: Exception) {
                emit(Result.Error(e))
            }
        } else {
            emit(Result.Success(emptyList()))
        }
    }.execute()

    fun getMatchesByDate(query: FixtureQuery): Flow<Result<List<Fixtures.Response>>> = flow {
        emit(Result.Loading())
        try {
            val fixtures = matchRepository.getFixtures(query)
            emit(Result.Success(fixtures.response))
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }.execute()

    fun filterMatches(matches: List<Fixtures.Response>, query: String): List<Fixtures.Response> {
        val normalized = query.trim().lowercase()
        if (normalized.isEmpty()) return matches
        return matches.filter { item ->
            val leagueName = item.league?.name.orEmpty().lowercase()
            val homeTeam = item.teams?.home?.name.orEmpty().lowercase()
            val awayTeam = item.teams?.away?.name.orEmpty().lowercase()
            val country = item.league?.country.orEmpty().lowercase()

            leagueName.contains(normalized) ||
                homeTeam.contains(normalized) ||
                awayTeam.contains(normalized) ||
                country.contains(normalized)
        }
    }
}
