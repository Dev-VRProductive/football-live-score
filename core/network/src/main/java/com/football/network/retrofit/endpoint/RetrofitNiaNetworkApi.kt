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
import com.football.model.Odds
import com.football.model.PlayerProfile
import com.football.model.PlayerSeasons
import com.football.model.PlayerSquad
import com.football.model.PlayerStatistics
import com.football.model.PollStats
import com.football.model.PollVoteRequest
import com.football.model.Standings
import com.football.model.SuggestedPlayers
import com.football.model.SuggestedTeams
import com.football.model.TeamCoach
import com.football.model.TeamStats
import com.football.model.Teams
import com.football.model.Transfers
import com.football.model.Trophies
import com.football.model.Venue
import com.football.network.BuildConfig
import com.football.network.datastore.RemoteUrlRepository
import com.football.network.retrofit.ResultCallAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query
import retrofit2.http.QueryMap
import javax.inject.Inject
import javax.inject.Singleton

interface RetrofitNiaNetworkApi {

    @GET(value = "fixtures")
    suspend fun getFixtures(@QueryMap map: HashMap<String, Any>): Fixtures


    @GET(value = "news")
    suspend fun getNewsByTopic(@QueryMap map: HashMap<String, Any>): Result<News>

    @GET(value = "news/{id}")
    suspend fun getNewsByArticleId(@retrofit2.http.Path("id") articleId: String): Result<News.Data>

    @Headers("Cache-Control: no-cache, no-store")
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


    // Confirmed via a raw curl outside the app entirely that api.format11.com's proxy
    // unconditionally injects its own "season":"2026" into the upstream api-sports.io call for
    // this route regardless of what the client sends — and api-sports.io's real
    // /players/seasons doesn't accept season at all ("The Season field do not exist"), so the
    // call always errors. This is a server-side bug with no client-side parameter fix; see
    // PlayerDetailViewModel.loadPlayerSeasons, which no longer depends on this endpoint.
    @GET(value = "players/seasons")
    suspend fun getPlayersSeason(@Query("player") teamId: String): PlayerSeasons


    @GET(value = "players/profiles")
    suspend fun getPlayersProfile(@QueryMap map: HashMap<String, Any>): PlayerProfile


    @GET(value = "players")
    suspend fun getPlayerStatistics(@QueryMap map: HashMap<String, Any>): PlayerStatistics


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

    @GET(value = "odds")
    suspend fun getOdds(@QueryMap map: HashMap<String, Any>): Odds

    @GET(value = "odds/live")
    suspend fun getOddsLive(@QueryMap map: HashMap<String, Any>): Odds

    @GET(value = "trophies")
    suspend fun getTrophies(@QueryMap map: HashMap<String, Any>): Trophies

    @GET(value = "youtube/videos")
    suspend fun getYouTubeVideos(
        @Query("type") type: String,
        @Query("id") id: String,
        @Query("q") query: String? = null,
        @Query("shorts") isShorts: Boolean? = null
    ): List<com.football.model.YoutubeVideo>

    @GET(value = "youtube/videos?type=hub")
    suspend fun getYouTubeVideoHub(): Map<String, List<com.football.model.YoutubeVideo>>

    @GET(value = "poll/stats")
    suspend fun getPollStats(@Query("fixtureId") fixtureId: Int): PollStats

    @retrofit2.http.POST(value = "poll/vote")
    suspend fun submitVote(@retrofit2.http.Body request: PollVoteRequest): retrofit2.Response<Unit>

    @GET(value = "ads")
    suspend fun getAdsConfig(): com.football.model.NetworkAdsConfig

    @GET(value = "v1/favorites/bootstrap")
    suspend fun getFavoritesBootstrap(
        @Query("country") country: String? = null
    ): com.football.model.FavoritesBootstrapResponse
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

    ) : NiaNetworkDataSource {
    var networkApi: RetrofitNiaNetworkApi? = null
    private var currentBaseUrl: String? = null // Store the current base URL
    private val networkJson = Json { ignoreUnknownKeys = true }
    private val apiMutex = Mutex()

    // Guarded by apiMutex: concurrent callers (multiple ViewModels/workers can call
    // getNetworkApi() at once) must not race to read/rebuild networkApi/currentBaseUrl,
    // and must not observe a half-rebuilt state.
    suspend fun getNetworkApi(): RetrofitNiaNetworkApi = apiMutex.withLock {
        val newBaseUrl = getCurrentBaseUrl()
        val currentApi = networkApi
        if (currentApi != null && currentBaseUrl == newBaseUrl) { // Check both API and URL
            return@withLock currentApi
        }
        currentBaseUrl = newBaseUrl
        val retrofit = Retrofit.Builder()
            .baseUrl(newBaseUrl)
            .addCallAdapterFactory(ResultCallAdapterFactory())
            .addConverterFactory(networkJson.asConverterFactory("application/json".toMediaType()))
            .client(
                client
            )
            .build()

        retrofit.create(RetrofitNiaNetworkApi::class.java).also { networkApi = it }
    }

    private suspend fun getCurrentBaseUrl(): String { // Helper function
        return withContext(Dispatchers.IO) { // Use withContext for suspending retrieval
            remoteUrlRepository.getString("BASE_URL").firstOrNull() ?: run {
                BuildConfig.BACKEND_URL // Replace with your actual fallback!
            }
        }
    }


    override suspend fun getFixtures(query: com.football.model.FixtureQuery) =
        getNetworkApi().getFixtures(query.toMap())

    override suspend fun getFixtureDetail(query: com.football.model.FixtureQuery): FixtureDetail =
        getNetworkApi().getFixtureDetail(query.toMap())

    override suspend fun getWidgetScore(query: com.football.model.FixtureQuery): FixtureDetail =
        getNetworkApi().getWidgetScore(query.toMap())


    override suspend fun getFixturesHeadtoHead(query: com.football.model.H2HQuery): FixtureH2H =
        getNetworkApi().getFixturesHeadtoHead(query.toMap())

    override suspend fun getLeagues(query: com.football.model.LeagueQuery): Result<Leagues> =
        getNetworkApi().getLeagues(query.toMap())

    override suspend fun getLeagueById(query: com.football.model.LeagueQuery): Result<Leagues> =
        getNetworkApi().getLeagues(query.toMap())


    override suspend fun getTeams(query: com.football.model.TeamQuery) =
        getNetworkApi().getTeams(query.toMap())

    override suspend fun getCoachs(teamId: Int): Result<List<TeamCoach>> =
        getNetworkApi().getCoachs(teamId)

    override suspend fun getPlayersSeason(teamId: String) = getNetworkApi().getPlayersSeason(teamId)

    override suspend fun getPlayersProfile(query: com.football.model.PlayerQuery) =
        getNetworkApi().getPlayersProfile(query.toMap())

    override suspend fun getPlayerStatistics(query: com.football.model.PlayerQuery) =
        getNetworkApi().getPlayerStatistics(query.toMap())

    override suspend fun getPlayerSquads(query: com.football.model.PlayerQuery) =
        getNetworkApi().getPlayerSquads(query.toMap())


    override suspend fun getTeamStatistics(query: com.football.model.TeamQuery): TeamStats =
        getNetworkApi().getTeamStatistics(query.toMap())

    override suspend fun getVenues(query: com.football.model.VenueQuery): Result<List<Venue>> =
        getNetworkApi().getVenues(query.toMap())

    override suspend fun getStandings(query: com.football.model.StandingQuery) =
        getNetworkApi().getStandings(query.toMap())

    override suspend fun getPredictions(fixture: String) = getNetworkApi().getPredictions(fixture)
    override suspend fun getTransfers(query: com.football.model.TransferQuery): Transfers =
        getNetworkApi().getTransfers(query.toMap())

    override suspend fun getInjuries(query: com.football.model.FixtureQuery): Injuries =
        getNetworkApi().getInjuries(query.toMap())

    override suspend fun getAllPlayer(query: com.football.model.PlayerQuery): AllPlayers =
        getNetworkApi().getAllPlayer(query.toMap())

    override suspend fun getSuggestedTeams(): SuggestedTeams =
        getNetworkApi().getSuggestedTeams()

    override suspend fun getSuggestedPlayers() =
        getNetworkApi().getSuggestedPlayers()


    override suspend fun getNewsByTopic(query: com.football.model.NewsQuery): Result<News> =
        getNetworkApi().getNewsByTopic(query.toMap())

    override suspend fun getNewsByArticleId(articleId: String): Result<News.Data> =
        getNetworkApi().getNewsByArticleId(articleId)

    override suspend fun getOdds(query: com.football.model.OddsQuery): Odds =
        getNetworkApi().getOdds(query.toMap())

    override suspend fun getOddsLive(query: com.football.model.OddsQuery): Odds =
        getNetworkApi().getOddsLive(query.toMap())

    override suspend fun getTrophies(query: com.football.model.TrophyQuery): Trophies =
        getNetworkApi().getTrophies(query.toMap())

    override suspend fun getYouTubeVideos(
        type: String,
        id: String,
        query: String?,
        isShorts: Boolean?
    ): List<com.football.model.YoutubeVideo> =
        getNetworkApi().getYouTubeVideos(type, id, query, isShorts)

    override suspend fun getYouTubeVideoHub(): Map<String, List<com.football.model.YoutubeVideo>> =
        getNetworkApi().getYouTubeVideoHub()

    override suspend fun getPollStats(fixtureId: Int): com.football.model.PollStats =
        getNetworkApi().getPollStats(fixtureId)

    override suspend fun submitVote(request: com.football.model.PollVoteRequest): retrofit2.Response<Unit> =
        getNetworkApi().submitVote(request)

    override suspend fun getAdsConfig(): com.football.model.NetworkAdsConfig =
        getNetworkApi().getAdsConfig()

    override suspend fun getFavoritesBootstrap(country: String?): com.football.model.FavoritesBootstrapResponse =
        getNetworkApi().getFavoritesBootstrap(country)
}
