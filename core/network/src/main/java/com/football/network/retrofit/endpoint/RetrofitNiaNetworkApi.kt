package com.football.network.retrofit.endpoint

import com.football.common.result.Result
import com.football.model.FixtureDetail
import com.football.model.FixtureEvents
import com.football.model.FixtureH2H
import com.football.model.FixtureLineup
import com.football.model.FixturePredictions
import com.football.model.FixtureStats
import com.football.model.Fixtures
import com.football.model.Injuries
import com.football.model.Leagues
import com.football.model.PlayerProfile
import com.football.model.PlayerSeasons
import com.football.model.PlayerSquad
import com.football.model.PlayerStatistics
import com.football.model.PlayerTeams
import com.football.model.PlayerTopAssists
import com.football.model.PlayerTopRedCard
import com.football.model.PlayerTopScores
import com.football.model.PlayerTopYellowCard
import com.football.model.Standings
import com.football.model.TeamCoach
import com.football.model.TeamStats
import com.football.model.Teams
import com.football.model.Transfers
import com.football.model.Venue
import com.football.network.BuildConfig
import com.football.network.datastore.RemoteUrlRepository
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query
import retrofit2.http.QueryMap
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

private const val TOKEN = BuildConfig.API_KEY_1

interface RetrofitNiaNetworkApi {

    @Headers(
        "x-rapidapi-key: $TOKEN",
        "x-rapidapi-host: v3.football.api-sports.io",
        "X-Firebase-AppCheck: $TOKEN"
    )
    @GET(value = "fixtures")
    suspend fun getFixtures(@QueryMap map: HashMap<String, Any>): Fixtures

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "fixtures")
    suspend fun getFixtureDetail(@QueryMap map: HashMap<String, Any>): FixtureDetail

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "fixtures/lineups")
    suspend fun getFixturesLineup(@QueryMap map: HashMap<String, Any>): FixtureLineup

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "fixtures/headtohead")
    suspend fun getFixturesHeadtoHead(@QueryMap map: HashMap<String, Any>): FixtureH2H

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "fixtures/events")
    suspend fun getFixturesEvents(@QueryMap map: HashMap<String, Any>): FixtureEvents

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "leagues")
    suspend fun getLeagues(@QueryMap map: HashMap<String, Any>): Leagues

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "leagues/seasons")
    suspend fun getLeagueSeasons(@QueryMap map: HashMap<String, Any>): Result<List<Int>>

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "teams")
    suspend fun getTeams(@QueryMap map: HashMap<String, Any>): Teams

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "coachs")
    suspend fun getCoachs(@Query("team") teamId: Int): Result<List<TeamCoach>>

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "players/seasons")
    suspend fun getPlayersSeason(@Query("player") teamId: String): PlayerSeasons

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "players/profiles")
    suspend fun getPlayersProfile(@QueryMap map: HashMap<String, Any>): PlayerProfile

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "players")
    suspend fun getPlayerStatistics(@QueryMap map: HashMap<String, Any>): PlayerStatistics

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "players/squads")
    suspend fun getPlayerSquads(@QueryMap map: HashMap<String, Any>): PlayerSquad

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "players/teams")
    suspend fun getPlayerTeams(@QueryMap map: HashMap<String, Any>): PlayerTeams

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "players/topscorers")
    suspend fun getPlayerTopScores(@QueryMap map: HashMap<String, Any>): PlayerTopScores

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "players/topassists")
    suspend fun getPlayerTopAssists(@QueryMap map: HashMap<String, Any>): PlayerTopAssists


    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "players/topyellowcards")
    suspend fun getPlayerTopYellowCard(@QueryMap map: HashMap<String, Any>): PlayerTopYellowCard

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "players/topyredcards")
    suspend fun getPlayerTopRedCard(@QueryMap map: HashMap<String, Any>): PlayerTopRedCard

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "teams/statistics")
    suspend fun getTeamStatistics(@QueryMap map: HashMap<String, Any>): TeamStats

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "venues")
    suspend fun getVenues(@QueryMap map: HashMap<String, Any>): Result<List<Venue>>

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "standings")
    suspend fun getStandings(@QueryMap map: HashMap<String, Any>): Standings

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "predictions")
    suspend fun getPredictions(@Query("fixture") fixture: String): FixturePredictions

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "fixtures/statistics")
    suspend fun getFixtureStats(@QueryMap map: HashMap<String, Any>): FixtureStats

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "transfers")
    suspend fun getTransfers(@QueryMap map: HashMap<String, Any>): Transfers

    @Headers("x-rapidapi-key: $TOKEN", "x-rapidapi-host: v3.football.api-sports.io")
    @GET(value = "injuries")
    suspend fun getInjuries(@QueryMap map: HashMap<String, Any>): Injuries

}

@Serializable
data class NetworkResponse<T>(
    val data: T,
)

/**
 * [Retrofit] backed [NiaNetworkDataSource]
 */
@Singleton
class RetrofitNiaNetwork @Inject constructor(
    networkJson: Json,
    okhttpCallFactory: dagger.Lazy<Call.Factory>,
    client: OkHttpClient,
    private val remoteUrlRepository: RemoteUrlRepository,
    gson: Gson
) : NiaNetworkDataSource {
    var networkApi: RetrofitNiaNetworkApi? = null
    private var currentBaseUrl: String? = null // Store the current base URL
    private val gsonConverterFactory = GsonConverterFactory.create(gson) // Create this only once
    suspend fun getNetworkApi(): RetrofitNiaNetworkApi {
        val currentApi = networkApi // Local variable to avoid multiple volatile reads

        if (currentApi != null && currentBaseUrl == getCurrentBaseUrl()) { // Check both API and URL
            return currentApi
        }
        currentBaseUrl = getCurrentBaseUrl()

        val retrofit = Retrofit.Builder()
            .baseUrl(currentBaseUrl)
            .addConverterFactory(gsonConverterFactory)
            .client(
                OkHttpClient().newBuilder()
                    .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
                    .connectTimeout(10000L, TimeUnit.MILLISECONDS)
                    .readTimeout(10000L, TimeUnit.MILLISECONDS)
                    .writeTimeout(10000L, TimeUnit.MILLISECONDS)
                    .build()
            )
            .build()

        networkApi = retrofit.create(RetrofitNiaNetworkApi::class.java)
        return networkApi!! // Return the newly created instance

    }

    private suspend fun getCurrentBaseUrl(): String { // Helper function
        return withContext(Dispatchers.IO) { // Use withContext for suspending retrieval
            remoteUrlRepository.getString("BASE_URL").firstOrNull() ?: run {
                BuildConfig.BACKEND_URL // Replace with your actual fallback!
            }
        }
    }


    override suspend fun getFixtures(map: HashMap<String, Any>) = getNetworkApi().getFixtures(map)
    override suspend fun getFixtureDetail(map: HashMap<String, Any>): FixtureDetail =
        getNetworkApi().getFixtureDetail(map)

    override suspend fun getFixturesLineup(map: HashMap<String, Any>): FixtureLineup =
        getNetworkApi().getFixturesLineup(map)

    override suspend fun getFixturesHeadtoHead(map: HashMap<String, Any>): FixtureH2H =
        getNetworkApi().getFixturesHeadtoHead(map)

    override suspend fun getFixturesEvents(map: HashMap<String, Any>): FixtureEvents =
        getNetworkApi().getFixturesEvents(map)

    override suspend fun getFixtureStats(map: HashMap<String, Any>): FixtureStats =
        getNetworkApi().getFixtureStats(map)

    override suspend fun getLeagues(map: HashMap<String, Any>): Leagues =
        getNetworkApi().getLeagues(map)

    override suspend fun getLeagueById(map: HashMap<String, Any>): Leagues =
        getNetworkApi().getLeagues(map)

    override suspend fun getLeagueSeasons(map: HashMap<String, Any>): Result<List<Int>> =
        getNetworkApi().getLeagueSeasons(map)

    override suspend fun getTeams(map: HashMap<String, Any>) = getNetworkApi().getTeams(map)

    override suspend fun getCoachs(teamId: Int): Result<List<TeamCoach>> =
        getNetworkApi().getCoachs(teamId)

    override suspend fun getPlayersSeason(teamId: String) = getNetworkApi().getPlayersSeason(teamId)

    override suspend fun getPlayersProfile(map: HashMap<String, Any>) =
        getNetworkApi().getPlayersProfile(map)

    override suspend fun getPlayerStatistics(map: HashMap<String, Any>) =
        getNetworkApi().getPlayerStatistics(map)

    override suspend fun getPlayerSquads(map: HashMap<String, Any>) =
        getNetworkApi().getPlayerSquads(map)

    override suspend fun getPlayerTeams(map: HashMap<String, Any>) =
        getNetworkApi().getPlayerTeams(map)

    override suspend fun getPlayerTopScores(map: HashMap<String, Any>) =
        getNetworkApi().getPlayerTopScores(map)

    override suspend fun getPlayerTopAssists(map: HashMap<String, Any>) =
        getNetworkApi().getPlayerTopAssists(map)

    override suspend fun getPlayerTopYellowCard(map: HashMap<String, Any>) =
        getNetworkApi().getPlayerTopYellowCard(map)

    override suspend fun getPlayerTopRedCard(map: HashMap<String, Any>) =
        getNetworkApi().getPlayerTopRedCard(map)

    override suspend fun getTeamStatistics(map: HashMap<String, Any>): TeamStats =
        getNetworkApi().getTeamStatistics(map)

    override suspend fun getVenues(map: HashMap<String, Any>): Result<List<Venue>> =
        getNetworkApi().getVenues(map)

    override suspend fun getStandings(map: HashMap<String, Any>) = getNetworkApi().getStandings(map)
    override suspend fun getPredictions(fixture: String) = getNetworkApi().getPredictions(fixture)
    override suspend fun getTransfers(map: HashMap<String, Any>): Transfers =
        getNetworkApi().getTransfers(map)

    override suspend fun getInjuries(hashMap: HashMap<String, Any>): Injuries =
        getNetworkApi().getInjuries(hashMap)
}