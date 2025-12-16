package com.football.network.retrofit.endpoint

import com.football.common.result.Result
import com.football.model.AllPlayers
import com.football.model.FixtureDetail
import com.football.model.FixtureH2H
import com.football.model.FixturePredictions
import com.football.model.Fixtures
import com.football.model.Injuries
import com.football.model.Leagues
import com.football.model.News
import com.football.model.NewsKeywords
import com.football.model.PlayerProfile
import com.football.model.PlayerSeasons
import com.football.model.PlayerSquad
import com.football.model.PlayerStatistics
import com.football.model.Standings
import com.football.model.SuggestedPlayers
import com.football.model.SuggestedTeams
import com.football.model.TeamCoach
import com.football.model.TeamStats
import com.football.model.Teams
import com.football.model.Transfers
import com.football.model.Venue
import com.football.network.BuildConfig
import com.football.network.datastore.RemoteUrlRepository
import com.football.network.retrofit.ResultCallAdapterFactory
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.QueryMap
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

const val TOKEN = BuildConfig.API_KEY_1

interface RetrofitNiaNetworkApi {

    @GET(value = "fixtures")
    suspend fun getFixtures(@QueryMap map: HashMap<String, Any>): Fixtures


    @GET(value = "news/trending-keywords")
    suspend fun getNewsTrendingKeywords(): Result<NewsKeywords>

    @GET(value = "news")
    suspend fun getNewsByTopic(@QueryMap map: HashMap<String, Any>): Result<News>

    @GET(value = "fixtures")
    suspend fun getFixtureDetail(@QueryMap map: HashMap<String, Any>): FixtureDetail

    @GET(value = "app-widgets")
    suspend fun getWidgetScore(@QueryMap map: HashMap<String, Any>): FixtureDetail

    @GET(value = "fixtures/headtohead")
    suspend fun getFixturesHeadtoHead(@QueryMap map: HashMap<String, Any>): FixtureH2H


    @GET(value = "leagues")
    suspend fun getLeagues(@QueryMap map: HashMap<String, Any>): Result<Leagues>


    @GET(value = "teams")
    suspend fun getTeams(@QueryMap map: HashMap<String, Any>): Teams


    @GET(value = "coachs")
    suspend fun getCoachs(@Query("team") teamId: Int): Result<List<TeamCoach>>


    @GET(value = "players/seasons")
    suspend fun getPlayersSeason(@Query("player") teamId: String): PlayerSeasons


    @GET(value = "players/profiles")
    suspend fun getPlayersProfile(@QueryMap map: HashMap<String, Any>): PlayerProfile


    @GET(value = "players")
    suspend fun getPlayerStatistics(@QueryMap map: HashMap<String, Any?>): PlayerStatistics


    @GET(value = "players/squads")
    suspend fun getPlayerSquads(@QueryMap map: HashMap<String, Any>): PlayerSquad


    @GET(value = "players/all")
    suspend fun getAllPlayer(@QueryMap map: HashMap<String, Any>): AllPlayers


    @GET(value = "teams/statistics")
    suspend fun getTeamStatistics(@QueryMap map: HashMap<String, Any>): TeamStats


    @GET(value = "venues")
    suspend fun getVenues(@QueryMap map: HashMap<String, Any>): Result<List<Venue>>


    @GET(value = "standings")
    suspend fun getStandings(@QueryMap map: HashMap<String, Any>): Standings


    @GET(value = "predictions")
    suspend fun getPredictions(@Query("fixture") fixture: String): FixturePredictions


    @GET(value = "transfers")
    suspend fun getTransfers(@QueryMap map: HashMap<String, Any>): Transfers


    @GET(value = "injuries")
    suspend fun getInjuries(@QueryMap map: HashMap<String, Any>): Injuries

    @GET(value = "suggestedTeams")
    suspend fun getSuggestedTeams(): SuggestedTeams

    @GET(value = "suggestedPlayers")
    suspend fun getSuggestedPlayers(): Result<SuggestedPlayers>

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
    private val client: OkHttpClient,
    private val remoteUrlRepository: RemoteUrlRepository,
    gson: Gson
) : NiaNetworkDataSource {
    var networkApi: RetrofitNiaNetworkApi? = null
    private var currentBaseUrl: String? = null // Store the current base URL
    private val gsonConverterFactory = GsonConverterFactory.create(gson) // Create this only once
    suspend fun getNetworkApi(): RetrofitNiaNetworkApi {
        val currentApi = networkApi // Local variable to avoid multiple volatile reads

        if (currentApi != null && currentBaseUrl == getCurrentBaseUrl()) { // Check both API and URL
            Timber.d("API_Logger BaseUrl: ${currentBaseUrl}")

            return currentApi
        }
        currentBaseUrl = getCurrentBaseUrl()
        Timber.d("API_Logger BaseUrl: ${currentBaseUrl}")

        val retrofit = Retrofit.Builder()
            .baseUrl(currentBaseUrl)
            .addCallAdapterFactory(ResultCallAdapterFactory())
            .addConverterFactory(gsonConverterFactory)
            .client(
                client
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

    override suspend fun getWidgetScore(map: HashMap<String, Any>): FixtureDetail =
        getNetworkApi().getWidgetScore(map)


    override suspend fun getFixturesHeadtoHead(map: HashMap<String, Any>): FixtureH2H =
        getNetworkApi().getFixturesHeadtoHead(map)

    override suspend fun getLeagues(map: HashMap<String, Any>): Result<Leagues> =
        getNetworkApi().getLeagues(map)

    override suspend fun getLeagueById(map: HashMap<String, Any>): Result<Leagues> =
        getNetworkApi().getLeagues(map)


    override suspend fun getTeams(map: HashMap<String, Any>) = getNetworkApi().getTeams(map)

    override suspend fun getCoachs(teamId: Int): Result<List<TeamCoach>> =
        getNetworkApi().getCoachs(teamId)

    override suspend fun getPlayersSeason(teamId: String) = getNetworkApi().getPlayersSeason(teamId)

    override suspend fun getPlayersProfile(map: HashMap<String, Any>) =
        getNetworkApi().getPlayersProfile(map)

    override suspend fun getPlayerStatistics(map: HashMap<String, Any?>) =
        getNetworkApi().getPlayerStatistics(map)

    override suspend fun getPlayerSquads(map: HashMap<String, Any>) =
        getNetworkApi().getPlayerSquads(map)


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

    override suspend fun getAllPlayer(hashMap: HashMap<String, Any>): AllPlayers =
        getNetworkApi().getAllPlayer(hashMap)

    override suspend fun getSuggestedTeams(): SuggestedTeams =
        getNetworkApi().getSuggestedTeams()

    override suspend fun getSuggestedPlayers() =
        getNetworkApi().getSuggestedPlayers()

    override suspend fun getTrendingNewsKeywords(): Result<NewsKeywords> =
        getNetworkApi().getNewsTrendingKeywords()

    override suspend fun getNewsByTopic(hashMap: HashMap<String, Any>): Result<News> =
        getNetworkApi().getNewsByTopic(hashMap)


}
