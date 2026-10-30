package com.football.domain.domain

import com.football.domain.fake.FakeLeagueRepository
import com.football.domain.fake.FakeMatchRepository
import com.football.domain.fake.FakeTeamRepository
import com.football.model.FixtureH2H
import com.football.model.Fixtures
import com.football.model.League
import com.football.model.Leagues
import com.football.model.TeamStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TeamCompareUseCaseTest {

    private lateinit var teamRepository: FakeTeamRepository
    private lateinit var leagueRepository: FakeLeagueRepository
    private lateinit var matchRepository: FakeMatchRepository
    private lateinit var teamCompareUseCase: TeamCompareUseCase

    @Before
    fun setup() {
        teamRepository = FakeTeamRepository()
        leagueRepository = FakeLeagueRepository()
        matchRepository = FakeMatchRepository()

        teamCompareUseCase = TeamCompareUseCase(
            teamRepository = teamRepository,
            leagueRepository = leagueRepository,
            matchRepository = matchRepository
        )
    }

    @Test
    fun `extractRecentForm returns empty list when stats or form is null or empty`() {
        assertTrue(teamCompareUseCase.extractRecentForm(null).isEmpty())
        assertTrue(teamCompareUseCase.extractRecentForm(TeamStats()).isEmpty())
        val emptyFormStats = TeamStats(response = TeamStats.Response(form = ""))
        assertTrue(teamCompareUseCase.extractRecentForm(emptyFormStats).isEmpty())
    }

    @Test
    fun `extractRecentForm extracts up to last 5 characters from form string`() {
        val stats3 = TeamStats(response = TeamStats.Response(form = "WDL"))
        assertEquals(listOf('W', 'D', 'L'), teamCompareUseCase.extractRecentForm(stats3))

        val stats5 = TeamStats(response = TeamStats.Response(form = "WWDLW"))
        assertEquals(listOf('W', 'W', 'D', 'L', 'W'), teamCompareUseCase.extractRecentForm(stats5))

        val statsLong = TeamStats(response = TeamStats.Response(form = "LLLLWWDLW"))
        assertEquals(listOf('W', 'W', 'D', 'L', 'W'), teamCompareUseCase.extractRecentForm(statsLong))
    }

    private fun testFixture(id: Int, statusShort: String) = Fixtures.Response(
        fixture = Fixtures.Response.Fixture(
            date = null,
            id = id,
            periods = null,
            status = Fixtures.Response.Fixture.Status(elapsed = null, long = null, short = statusShort),
            timestamp = null,
            timezone = null,
            venue = null
        ),
        goals = null,
        league = null,
        score = null,
        teams = null
    )

    @Test
    fun `filterUpcomingMatches filters out completed matches and keeps upcoming ones`() {
        val h2h = FixtureH2H(
            response = listOf(
                testFixture(1, "FT"),
                testFixture(2, "NS"),
                testFixture(3, "AET"),
                testFixture(4, "TBD"),
                testFixture(5, "1H")
            )
        )

        val upcoming = teamCompareUseCase.filterUpcomingMatches(h2h)
        assertEquals(3, upcoming.size)
        assertEquals(listOf(2, 4, 5), upcoming.map { it.fixture?.id })
    }

    @Test
    fun `resolveLeagueAndSeason defaults to first league and its last season when no preference specified`() {
        val s2022 = Leagues.Response.Season(year = 2022)
        val s2023 = Leagues.Response.Season(year = 2023)
        val league1 = Leagues.Response(
            league = League(id = 39, name = "Premier League"),
            seasons = listOf(s2022, s2023)
        )
        val league2 = Leagues.Response(
            league = League(id = 2, name = "Champions League"),
            seasons = listOf(s2023)
        )
        val leagues = listOf(league1, league2)

        val resolved = teamCompareUseCase.resolveLeagueAndSeason(leagues)
        assertEquals(39, resolved.selectedLeague?.league?.id)
        assertEquals(2023, resolved.selectedSeason?.year)
    }

    @Test
    fun `resolveLeagueAndSeason matches preferred league and season year correctly`() {
        val s2022 = Leagues.Response.Season(year = 2022)
        val s2023 = Leagues.Response.Season(year = 2023)
        val league1 = Leagues.Response(
            league = League(id = 39, name = "Premier League"),
            seasons = listOf(s2022, s2023)
        )
        val league2 = Leagues.Response(
            league = League(id = 140, name = "La Liga"),
            seasons = listOf(s2022, s2023)
        )
        val leagues = listOf(league1, league2)

        val resolved = teamCompareUseCase.resolveLeagueAndSeason(
            leagues = leagues,
            preferredLeagueId = 140,
            preferredSeasonYear = 2022
        )
        assertEquals(140, resolved.selectedLeague?.league?.id)
        assertEquals(2022, resolved.selectedSeason?.year)
    }

    @Test
    fun `calculateComparisonBundle returns stat sections for single and double team comparisons`() {
        val t1Stats = TeamStats.Response(
            cleanSheet = TeamStats.CleanSheet(total = 12),
            goals = TeamStats.Response.Goals(
                forX = TeamStats.Response.Goals.Against(
                    average = TeamStats.Average(total = "2.1")
                ),
                against = TeamStats.Response.Goals.Against(
                    average = TeamStats.Average(total = "0.8")
                )
            )
        )
        val t2Stats = TeamStats.Response(
            cleanSheet = TeamStats.CleanSheet(total = 8),
            goals = TeamStats.Response.Goals(
                forX = TeamStats.Response.Goals.Against(
                    average = TeamStats.Average(total = "1.5")
                ),
                against = TeamStats.Response.Goals.Against(
                    average = TeamStats.Average(total = "1.2")
                )
            )
        )

        val bundle = teamCompareUseCase.calculateComparisonBundle(
            t1 = t1Stats,
            t2 = t2Stats,
            hasTeam2 = true
        )

        assertTrue(bundle.topStats.isNotEmpty())
        assertTrue(bundle.attackStats.isNotEmpty())
        assertTrue(bundle.defenceStats.isNotEmpty())
        assertTrue(bundle.disciplineStats.isNotEmpty())

        val cleanSheetsRow = bundle.topStats.find { it.title.contains("Clean", ignoreCase = true) }
        assertEquals("12", cleanSheetsRow?.leftValue)
        assertEquals("8", cleanSheetsRow?.rightValue)
    }
}
