package com.football.domain.domain

import android.util.Log
import com.football.common.Utils
import com.football.common.extensions.callApiEveryMinute
import com.football.common.extensions.execute
import com.football.common.extensions.toDateFormat
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.Result
import com.football.data.repository.match.MatchRepository
import com.football.data.util.sumIfExist
import com.football.model.AdItem
import com.football.model.FixtureDetail
import com.football.model.FixtureDetail.Response.Lineup.StartXI
import com.football.model.FixtureH2H
import com.football.model.FixturePredictions
import com.football.model.HideAll
import com.football.model.LeagueDateResponse
import com.football.model.LeagueResponse
import com.football.model.ListItem
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class MatchUseCase @Inject constructor(private val matchRepository: MatchRepository) {

    private var teamName1: Int = 0

    val matchStatsSum = hashMapOf<String, Pair<Int, ArrayList<Int>>>()

    fun getTeam1Id() = teamName1
    fun getMatchStatSum(stats: List<FixtureDetail.Response.Statistic?>?): HashMap<String, Pair<Int, ArrayList<Int>>> {
        if (stats?.isNotEmpty() == true) {
            stats.map {
                it?.statistics?.map { stat ->
                    stat?.type?.let { stateType ->
                        stat.value?.let { stateValue ->
                            val value = stateValue.replace("%", "").replace(".", "").toInt()
                            matchStatsSum[stateType] = Pair(
                                sumIfExist(
                                    matchStatsSum.map { sum -> sum.key to sum.value.first }.toMap(),
                                    stateType,
                                    value
                                ), matchStatsSum[stateType]?.second ?: arrayListOf()
                            )
                            matchStatsSum[stateType]?.second?.add(value)

                        }

                    }
                }
            }

        }
        return matchStatsSum
    }

    fun get20Dates() = Utils.generateDateSequenceAsLong()

    fun getFixtures(hashMap: HashMap<String, Any>) = flow {
        mapResponse(hashMap)
    }.execute()

    private suspend fun FlowCollector<Result.Success<List<ListItem>>>.mapResponse(hashMap: HashMap<String, Any>) {
        val listItems = arrayListOf<ListItem>()
        val isSingleMatch = hashMap.contains("id")
        matchRepository.getFixtures(hashMap).response.apply {
            if (hashMap.contains("id")) {
                teamName1 = this[0].teams?.home?.id ?: 0
                listItems.addAll(this)
            } else if (hashMap.contains("league")) {
                groupBy {
                    it.fixture?.date?.toDateFormat()
                }.map { (date, fixtures) ->
                    listItems.add(LeagueDateResponse(date = date, leagueFixtures = fixtures))
                }
                listItems.addAll(this)
            } else {
                groupBy {
                    it.league
                }.map { (leagues, fixtures) ->
                    listItems.add(LeagueResponse(league = leagues, leagueFixtures = fixtures))
                }
            }
        }

        if (!isSingleMatch) {
            listItems.add(5, AdItem(-1))
            listItems.add(4, HideAll(-1))

        }

        emit(Result.Success(listItems))
    }
    fun getFixtureDetailOnce(hashMap: HashMap<String, Any>) = flow {
        mapFixtureDetailOnce(hashMap)
    }.execute()

    private suspend fun FlowCollector<Result.Success<FixtureDetail.Response>>.mapFixtureDetailOnce(
        hashMap: HashMap<String, Any>
    ) {
        matchRepository.getFixtureDetail(hashMap).response?.firstOrNull()?.apply {
            teamName1 = this.teams?.home?.id ?: 0

            this.lineups?.forEach { lineup ->
                val player = players?.firstOrNull { player ->
                    player?.team?.id==lineup?.team?.id
                }
                lineup?.startXI = mapLineupPlayers(lineup?.startXI, player?.players)

            }

            emit(Result.Success(this))
        }
    }
    //
    fun getFixtureDetail(hashMap: HashMap<String, Any>) = callApiEveryMinute {
        mapFixtureDetail(hashMap)
    }

    private suspend fun mapFixtureDetail(
        hashMap: HashMap<String, Any>
    ): Result<FixtureDetail.Response> {
        val response = matchRepository.getFixtureDetail(hashMap).response?.firstOrNull()

        // If response is null, emit an error
        if (response == null) {
            return Result.Error(Exception("No fixture details found"))
        }

        // Map and transform data
        response.apply {
            teamName1 = this.teams?.home?.id ?: 0

            this.lineups?.forEach { lineup ->
                val player = players?.firstOrNull { player ->
                    player?.team?.id == lineup?.team?.id
                }
                lineup?.startXI = mapLineupPlayers(lineup?.startXI, player?.players)
            }
        }

        // Emit the transformed response
        return Result.Success(response)
    }
    private fun mapLineupPlayers(
        startXI: List<StartXI?>?,
        players: List<FixtureDetail.Response.Player.Player?>?
    ): List<StartXI?>? {
        if (startXI == null || players == null) {
            Log.e("mapFixtureDetail", "Missing data: startXI or players is null")
            return startXI
        }
        return startXI.map { lineupPlayer ->
            lineupPlayer?.let { lineup ->
                // Find matching player by ID
                val matchingPlayer = players.firstOrNull { player ->
                    player?.player?.id == lineup.player?.id
                }

                // Map player details
                val rating = matchingPlayer?.statistics?.firstOrNull()?.games?.rating
                lineup.player = lineup.player?.copy(
                    photo = matchingPlayer?.player?.photo,
                    rating = rating ?: "N/A"
                )
            }
            lineupPlayer
        }
    }

    fun getHead2Head(hashMap: HashMap<String, Any>) = flow {
        mapHead2Head(hashMap)
    }.execute()

    private suspend fun FlowCollector<Result.Success<FixtureH2H>>.mapHead2Head(hashMap: HashMap<String, Any>) {
        val response = matchRepository.getHeadToHead(hashMap)
        val totalMatches = response.response.size
        val totalHomeWins = response.response.filter { it.teams?.home?.winner == true }.size
        val totalHomeLoss = response.response.filter { it.teams?.home?.winner == false }.size
        val totalHomeDraw = response.response.filter { it.teams?.home?.winner == null }.size

        val totalAwayWins = response.response.filter { it.teams?.away?.winner == true }.size
        val totalAwayLoss = response.response.filter { it.teams?.away?.winner == false }.size
        val totalAwayDraw = response.response.filter { it.teams?.away?.winner == null }.size
        response.header.home = FixtureH2H.Header(
            totalMatches = totalMatches,
            totalWins = totalHomeWins,
            totalLoss = totalHomeLoss,
            totalDraws = totalHomeDraw
        )
        response.header.away = FixtureH2H.Header(
            totalMatches = totalMatches,
            totalWins = totalAwayWins,
            totalLoss = totalAwayLoss,
            totalDraws = totalAwayDraw
        )
        emit(Result.Success(response))
    }


    fun getPredictions(fixtureId: Int) = flow {
        mapFixturePredictions(fixtureId)
    }.execute()

    private suspend fun FlowCollector<Result.Success<FixturePredictions>>.mapFixturePredictions(
        fixtureId: Int
    ) {
        val response = matchRepository.getPredictions(fixtureId)
        Log.e(
            "EventScreen: ",
            response.toStringOrEmpty()
        )
        emit(Result.Success(response))
    }


}