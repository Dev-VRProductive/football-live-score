package com.football.domain.domain

import com.football.common.MatchItem
import com.football.common.R
import com.football.domain.fake.FakeDataStoreRepository
import com.football.domain.fake.FakeFavoriteRepository
import com.football.domain.fake.FakeMatchRepository
import com.football.domain.fake.FakePollRepository
import com.football.common.result.Result
import com.football.model.FixtureDetail
import com.football.model.FixtureQuery
import com.football.model.Fixtures
import com.football.model.League
import com.football.model.LeagueResponse
import com.football.model.ListItem
import com.football.model.Team
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MatchUseCaseTest {

    private lateinit var matchRepository: FakeMatchRepository
    private lateinit var favoriteRepository: FakeFavoriteRepository
    private lateinit var matchUseCase: MatchUseCase

    @Before
    fun setup() {
        matchRepository = FakeMatchRepository()
        favoriteRepository = FakeFavoriteRepository()
        matchUseCase = MatchUseCase(
            matchRepository = matchRepository,
            favoriteRepository = favoriteRepository,
            dataStoreRepository = FakeDataStoreRepository(),
            pollRepository = FakePollRepository()
        )
    }

    // --- getMatchStatSum / remapStats ---

    private fun statistic(type: String, value: String) =
        FixtureDetail.Response.Statistic.Statistic(type = type, value = value)

    @Test
    fun `getMatchStatSum sums both teams and keeps per-team values in order`() {
        val stats = listOf(
            FixtureDetail.Response.Statistic(
                statistics = listOf(
                    statistic("Ball Possession", "60%"),
                    statistic("Shots on Goal", "5")
                )
            ),
            FixtureDetail.Response.Statistic(
                statistics = listOf(
                    statistic("Ball Possession", "40%"),
                    statistic("Shots on Goal", "3")
                )
            )
        )

        val result = matchUseCase.getMatchStatSum(stats)

        val possession = result[R.string.ball_possession]
        assertEquals(100, possession?.first)
        assertEquals(listOf(60, 40), possession?.second)

        val shotsOnGoal = result[R.string.shots_on_goal]
        assertEquals(8, shotsOnGoal?.first)
        assertEquals(listOf(5, 3), shotsOnGoal?.second)
    }

    @Test
    fun `getMatchStatSum treats a missing stat for one team as zero, not a crash`() {
        // Only the home team reports Corner Kicks; away team's stat entry is absent entirely.
        val stats = listOf(
            FixtureDetail.Response.Statistic(statistics = listOf(statistic("Corner Kicks", "4"))),
            FixtureDetail.Response.Statistic(statistics = listOf(statistic("Fouls", "2")))
        )

        val result = matchUseCase.getMatchStatSum(stats)

        val corners = result[R.string.corner_kicks]
        assertEquals(4, corners?.first)
        assertEquals(listOf(4, 0), corners?.second)
    }

    @Test
    fun `getMatchStatSum strips percent signs and decimal points before parsing`() {
        val stats = listOf(
            FixtureDetail.Response.Statistic(statistics = listOf(statistic("Passes %", "84.5%"))),
            FixtureDetail.Response.Statistic(statistics = listOf(statistic("Passes %", "15.2%")))
        )

        val result = matchUseCase.getMatchStatSum(stats)

        // "84.5%" -> strip '%' and '.' -> "845"; this documents the current (somewhat crude)
        // parsing behavior for decimal stat values rather than silently crashing on them.
        assertEquals(listOf(845, 152), result[R.string.passes]?.second)
    }

    @Test
    fun `getMatchStatSum returns an empty map for null or empty stats`() {
        assertTrue(matchUseCase.getMatchStatSum(null).isEmpty())
        assertTrue(matchUseCase.getMatchStatSum(emptyList()).isEmpty())
    }

    @Test
    fun `getMatchStatSum orders results by MatchStats declaration order, not input order`() {
        val stats = listOf(
            FixtureDetail.Response.Statistic(
                statistics = listOf(
                    statistic("Red Cards", "1"),
                    statistic("Ball Possession", "50%")
                )
            ),
            FixtureDetail.Response.Statistic(
                statistics = listOf(
                    statistic("Red Cards", "0"),
                    statistic("Ball Possession", "50%")
                )
            )
        )

        val result = matchUseCase.getMatchStatSum(stats)

        // Ball Possession is declared before Red Cards in MatchStats, regardless of input order.
        assertEquals(
            listOf(R.string.ball_possession, R.string.red_cards),
            result.keys.toList()
        )
    }

    // --- getTabsToBeActive ---

    @Test
    fun `getTabsToBeActive shows PREVIEW for a not-started match`() {
        val match = FixtureDetail.Response(
            fixture = FixtureDetail.Response.Fixture(
                status = FixtureDetail.Response.Fixture.Status(
                    short = "NS"
                )
            )
        )

        val tabs = matchUseCase.getTabsToBeActive(match)

        assertTrue(tabs.contains(MatchItem.PREVIEW))
        assertFalse(tabs.contains(MatchItem.SUMMARY))
        assertFalse(tabs.contains(MatchItem.EVENTS))
    }

    @Test
    fun `getTabsToBeActive shows SUMMARY for a finished match`() {
        val match = FixtureDetail.Response(
            fixture = FixtureDetail.Response.Fixture(
                status = FixtureDetail.Response.Fixture.Status(
                    short = "FT"
                )
            )
        )

        val tabs = matchUseCase.getTabsToBeActive(match)

        assertTrue(tabs.contains(MatchItem.SUMMARY))
        assertFalse(tabs.contains(MatchItem.PREVIEW))
        assertFalse(tabs.contains(MatchItem.EVENTS))
    }

    @Test
    fun `getTabsToBeActive shows EVENTS for a live match`() {
        val match = FixtureDetail.Response(
            fixture = FixtureDetail.Response.Fixture(
                status = FixtureDetail.Response.Fixture.Status(
                    short = "1H"
                )
            )
        )

        val tabs = matchUseCase.getTabsToBeActive(match)

        assertTrue(tabs.contains(MatchItem.EVENTS))
        assertFalse(tabs.contains(MatchItem.SUMMARY))
        assertFalse(tabs.contains(MatchItem.PREVIEW))
    }

    @Test
    fun `getTabsToBeActive always includes TABLE and H2H`() {
        val tabs = matchUseCase.getTabsToBeActive(null)

        assertTrue(tabs.contains(MatchItem.TABLE))
        assertTrue(tabs.contains(MatchItem.H2H))
    }

    @Test
    fun `getTabsToBeActive only adds STATS when statistics are present`() {
        val withoutStats = FixtureDetail.Response(statistics = emptyList())
        val withStats = FixtureDetail.Response(
            statistics = listOf(
                FixtureDetail.Response.Statistic(
                    statistics = listOf(
                        statistic(
                            "Fouls",
                            "1"
                        )
                    )
                )
            )
        )

        assertFalse(matchUseCase.getTabsToBeActive(withoutStats).contains(MatchItem.STATS))
        assertTrue(matchUseCase.getTabsToBeActive(withStats).contains(MatchItem.STATS))
    }

    // --- getHomeMatches favorite filtering ---

    private fun createFixture(
        fixtureId: Int,
        leagueId: Int,
        leagueName: String,
        homeTeamId: Int,
        homeTeamName: String,
        awayTeamId: Int,
        awayTeamName: String,
        statusShort: String? = null
    ): Fixtures.Response {
        return Fixtures.Response(
            fixture = Fixtures.Response.Fixture(
                id = fixtureId,
                date = "2026-10-21T18:00:00+00:00",
                timestamp = 1792692000L,
                timezone = "UTC",
                periods = null,
                status = statusShort?.let { Fixtures.Response.Fixture.Status(elapsed = 45, long = "Halftime", short = it) },
                venue = null
            ),
            goals = null,
            league = League(id = leagueId, name = leagueName),
            score = null,
            teams = Fixtures.Response.Teams(
                home = Fixtures.Response.Teams.Away(id = homeTeamId, name = homeTeamName, logo = null, winner = null),
                away = Fixtures.Response.Teams.Away(id = awayTeamId, name = awayTeamName, logo = null, winner = null)
            )
        )
    }

    @Test
    fun `getHomeMatches treats HT (half-time paused) match as live and prioritizes it at top`() = runTest {
        val favLeague = League(id = 39, name = "Premier League")
        favoriteRepository.addLeagueToFavorite(favLeague, false)

        val unstartedMatch = createFixture(1, 39, "Premier League", 42, "Arsenal", 49, "Chelsea", statusShort = "NS")
        val halfTimeMatch = createFixture(2, 39, "Premier League", 50, "Man City", 33, "Man United", statusShort = "HT")

        matchRepository.fixtures = Fixtures(listOf(unstartedMatch, halfTimeMatch))

        val result = matchUseCase.getHomeMatches(FixtureQuery(date = "2026-10-21"), onlyFavorites = true)
            .first { it is Result.Success } as Result.Success<List<ListItem>>

        val leagueResponse = result.data.filterIsInstance<LeagueResponse>().first()
        val fixtures = leagueResponse.leagueFixtures.orEmpty()
        assertEquals(2, fixtures.size)
        // HT match must be prioritized first over NS match
        assertEquals(2, fixtures[0].fixture?.id)
        assertEquals("HT", fixtures[0].fixture?.status?.short)
        assertEquals(1, fixtures[1].fixture?.id)
    }

    @Test
    fun `getHomeMatches filters to only favorite league and favorite team matches when onlyFavorites is true`() = runTest {
        val favLeague = League(id = 39, name = "Premier League")
        val favTeam = Team(id = 541, name = "Real Madrid")
        favoriteRepository.addLeagueToFavorite(favLeague, false)
        favoriteRepository.addTeamToFavorite(favTeam, false)

        // 1. Match in favorite league (Premier League)
        val plMatch = createFixture(1, 39, "Premier League", 42, "Arsenal", 49, "Chelsea")
        // 2. Match in non-favorite league (Copa Del Rey), but favorite team is playing (Real Madrid)
        val cdrFavMatch = createFixture(2, 143, "Copa del Rey", 541, "Real Madrid", 999, "Cacereño")
        // 3. Match in non-favorite league (Copa Del Rey), no favorite team
        val cdrOtherMatch = createFixture(3, 143, "Copa del Rey", 888, "Ceuta", 777, "Elche")
        // 4. Match in non-favorite league (Serie A), neither team is favorite
        val serieAMatch = createFixture(4, 135, "Serie A", 505, "Inter", 489, "Milan")

        matchRepository.fixtures = Fixtures(listOf(plMatch, cdrFavMatch, cdrOtherMatch, serieAMatch))

        val result = matchUseCase.getHomeMatches(FixtureQuery(date = "2026-10-21"), onlyFavorites = true)
            .first { it is Result.Success } as Result.Success<List<ListItem>>

        val leagueResponses = result.data.filterIsInstance<LeagueResponse>()
        assertEquals(2, leagueResponses.size)

        // Favorite team's league response (Copa del Rey) should only contain the Real Madrid match
        val cdrResponse = leagueResponses.find { it.league?.id == 143 }
        assertEquals(1, cdrResponse?.leagueFixtures?.size)
        assertEquals(2, cdrResponse?.leagueFixtures?.first()?.fixture?.id)

        // Premier League response should contain plMatch
        val plResponse = leagueResponses.find { it.league?.id == 39 }
        assertEquals(1, plResponse?.leagueFixtures?.size)
        assertEquals(1, plResponse?.leagueFixtures?.first()?.fixture?.id)
    }

    @Test
    fun `getHomeMatches includes all matches when onlyFavorites is false`() = runTest {
        val favLeague = League(id = 39, name = "Premier League")
        favoriteRepository.addLeagueToFavorite(favLeague, false)

        val plMatch = createFixture(1, 39, "Premier League", 42, "Arsenal", 49, "Chelsea")
        val serieAMatch = createFixture(4, 135, "Serie A", 505, "Inter", 489, "Milan")
        matchRepository.fixtures = Fixtures(listOf(plMatch, serieAMatch))

        val result = matchUseCase.getHomeMatches(FixtureQuery(date = "2026-10-21"), onlyFavorites = false)
            .first { it is Result.Success } as Result.Success<List<ListItem>>

        val leagueResponses = result.data.filterIsInstance<LeagueResponse>()
        assertEquals(2, leagueResponses.size)
    }

    @Test
    fun `getHomeMatches falls back to all matches when user has no favorites`() = runTest {
        val plMatch = createFixture(1, 39, "Premier League", 42, "Arsenal", 49, "Chelsea")
        val serieAMatch = createFixture(4, 135, "Serie A", 505, "Inter", 489, "Milan")
        matchRepository.fixtures = Fixtures(listOf(plMatch, serieAMatch))

        val result = matchUseCase.getHomeMatches(FixtureQuery(date = "2026-10-21"), onlyFavorites = true)
            .first { it is Result.Success } as Result.Success<List<ListItem>>

        val leagueResponses = result.data.filterIsInstance<LeagueResponse>()
        assertEquals(2, leagueResponses.size)
    }

    @Test
    fun `getHomeMatches filters live matches to only favorites when onlyFavorites is true`() = runTest {
        val favLeague = League(id = 39, name = "Premier League")
        favoriteRepository.addLeagueToFavorite(favLeague, false)

        val liveFavMatch = createFixture(1, 39, "Premier League", 42, "Arsenal", 49, "Chelsea", statusShort = "1H")
        val liveNonFavMatch = createFixture(2, 135, "Serie A", 505, "Inter", 489, "Milan", statusShort = "2H")
        matchRepository.fixtures = Fixtures(listOf(liveFavMatch, liveNonFavMatch))

        val result = matchUseCase.getHomeMatches(FixtureQuery(date = "2026-10-21", status = "1H-2H"), onlyFavorites = true)
            .first { it is Result.Success } as Result.Success<List<ListItem>>

        val leagueResponses = result.data.filterIsInstance<LeagueResponse>()
        assertEquals(1, leagueResponses.size)
        assertEquals(39, leagueResponses.first().league?.id)
        assertEquals(1, leagueResponses.first().leagueFixtures?.first()?.fixture?.id)
    }

    @Test
    fun `getLiveMatchCount counts only favorite live matches when onlyFavorites is true`() = runTest {
        val favLeague = League(id = 39, name = "Premier League")
        favoriteRepository.addLeagueToFavorite(favLeague, false)

        val liveFavMatch = createFixture(1, 39, "Premier League", 42, "Arsenal", 49, "Chelsea", statusShort = "1H")
        val liveNonFavMatch = createFixture(2, 135, "Serie A", 505, "Inter", 489, "Milan", statusShort = "2H")
        matchRepository.fixtures = Fixtures(listOf(liveFavMatch, liveNonFavMatch))

        val countFav = matchUseCase.getLiveMatchCount("2026-10-21", "UTC", onlyFavorites = true).first()
        assertEquals(1, countFav)

        val countAll = matchUseCase.getLiveMatchCount("2026-10-21", "UTC", onlyFavorites = false).first()
        assertEquals(2, countAll)
    }
}
