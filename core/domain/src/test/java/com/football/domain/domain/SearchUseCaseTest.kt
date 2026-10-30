package com.football.domain.domain

import com.football.common.result.Result
import com.football.domain.fake.FakeDataStoreRepository
import com.football.domain.fake.FakeFavoriteRepository
import com.football.domain.fake.FakeLeagueRepository
import com.football.domain.fake.FakeMatchRepository
import com.football.domain.fake.FakePlayerRepository
import com.football.domain.fake.FakeTeamRepository
import com.football.model.Fixtures
import com.football.model.League
import com.football.model.Player
import com.football.model.PlayerProfile
import com.football.model.SuggestedPlayers
import com.football.model.Team
import com.football.model.Teams
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SearchUseCaseTest {

    private lateinit var leagueUseCase: LeagueUseCase
    private lateinit var teamRepository: FakeTeamRepository
    private lateinit var playerRepository: FakePlayerRepository
    private lateinit var matchRepository: FakeMatchRepository
    private lateinit var searchUseCase: SearchUseCase

    @Before
    fun setup() {
        val localeProvider = object : com.football.domain.repository.DeviceLocaleProvider {
            override fun getLocaleCountry(): String = "EN"
            override fun getCountryCode(): String = "US"
        }
        val coreUseCase = CoreUseCase(localeProvider)

        leagueUseCase = LeagueUseCase(
            leagueRepository = FakeLeagueRepository(),
            dataStoreRepository = FakeDataStoreRepository(),
            coreUseCase = coreUseCase
        )
        teamRepository = FakeTeamRepository()
        playerRepository = FakePlayerRepository()
        matchRepository = FakeMatchRepository()

        searchUseCase = SearchUseCase(
            leagueUseCase = leagueUseCase,
            teamRepository = teamRepository,
            playerRepository = playerRepository,
            matchRepository = matchRepository
        )
    }

    @Test
    fun `searchTeams with query length 3 or less emits empty list without querying repository`() = runTest {
        val result = searchUseCase.searchTeams("Bar").filterIsInstance<Result.Success<*>>().first()
        assertTrue((result.data as List<*>).isEmpty())
    }

    @Test
    fun `searchTeams with query length greater than 3 queries repository and emits teams`() = runTest {
        teamRepository.teams = Teams(
            response = listOf(
                Teams.Response(team = Team(id = 529, name = "Barcelona"))
            )
        )

        val result = searchUseCase.searchTeams("Barca").filterIsInstance<Result.Success<*>>().first()
        val list = result.data as List<*>
        assertEquals(1, list.size)
    }

    @Test
    fun `searchPlayers with query length 3 or less emits empty list without querying repository`() = runTest {
        val result = searchUseCase.searchPlayers("Leo").filterIsInstance<Result.Success<*>>().first()
        assertTrue((result.data as List<*>).isEmpty())
    }

    @Test
    fun `searchPlayers with query length greater than 3 queries repository and emits players`() = runTest {
        playerRepository.playerProfile = PlayerProfile(
            response = listOf(
                PlayerProfile.Response(player = PlayerProfile.Response.Player(id = 154, name = "Lionel Messi"))
            )
        )

        val result = searchUseCase.searchPlayers("Messi").filterIsInstance<Result.Success<*>>().first()
        val list = result.data as List<*>
        assertEquals(1, list.size)
    }

    private fun createFixture(
        id: Int,
        homeTeamName: String,
        awayTeamName: String,
        leagueName: String,
        country: String
    ): Fixtures.Response = Fixtures.Response(
        fixture = Fixtures.Response.Fixture(
            id = id,
            date = "2026-10-24T12:00:00Z",
            timestamp = 1792692000L,
            timezone = "UTC",
            periods = null,
            status = null,
            venue = null
        ),
        goals = null,
        league = League(id = id, name = leagueName, country = country),
        score = null,
        teams = Fixtures.Response.Teams(
            home = Fixtures.Response.Teams.Away(id = 1, name = homeTeamName, logo = null, winner = null),
            away = Fixtures.Response.Teams.Away(id = 2, name = awayTeamName, logo = null, winner = null)
        )
    )

    @Test
    fun `filterMatches correctly filters fixtures by home team, away team, league, and country`() {
        val match1 = createFixture(1, "Arsenal", "Chelsea", "Premier League", "England")
        val match2 = createFixture(2, "Real Madrid", "Barcelona", "La Liga", "Spain")
        val allMatches = listOf(match1, match2)

        // Empty query returns all
        assertEquals(2, searchUseCase.filterMatches(allMatches, "").size)

        // Filter by home team
        val byHome = searchUseCase.filterMatches(allMatches, "arsenal")
        assertEquals(1, byHome.size)
        assertEquals(1, byHome[0].fixture?.id)

        // Filter by away team
        val byAway = searchUseCase.filterMatches(allMatches, "barcelona")
        assertEquals(1, byAway.size)
        assertEquals(2, byAway[0].fixture?.id)

        // Filter by league
        val byLeague = searchUseCase.filterMatches(allMatches, "premier")
        assertEquals(1, byLeague.size)
        assertEquals(1, byLeague[0].fixture?.id)

        // Filter by country
        val byCountry = searchUseCase.filterMatches(allMatches, "spain")
        assertEquals(1, byCountry.size)
        assertEquals(2, byCountry[0].fixture?.id)

        // Non-matching query returns empty
        val byNone = searchUseCase.filterMatches(allMatches, "Bundesliga")
        assertEquals(0, byNone.size)
    }

    @Test
    fun `getSuggestedPlayers emits filtered list of players on success`() = runTest {
        playerRepository.suggestedPlayers = Result.Success(
            SuggestedPlayers(
                players = listOf(
                    Player(id = 1, name = "Mbappe"),
                    null,
                    Player(id = 2, name = "Haaland")
                )
            )
        )

        val result = searchUseCase.getSuggestedPlayers().filterIsInstance<Result.Success<List<Player>>>().first()
        assertEquals(2, result.data.size)
        assertEquals("Mbappe", result.data[0].name)
        assertEquals("Haaland", result.data[1].name)
    }
}
