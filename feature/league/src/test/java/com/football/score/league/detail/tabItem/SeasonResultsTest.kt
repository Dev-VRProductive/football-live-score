package com.football.score.league.detail.tabItem

import com.football.model.Fixtures
import com.football.model.League
import com.football.model.Leagues
import com.football.model.Standings
import com.football.model.Team
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SeasonResultsTest {

    private fun standing(rank: Int, name: String, points: Int) =
        Standings.Response.League.Standing(rank = rank, team = Team(name = name, logo = "$name.png"), points = points)

    private fun final(round: String, status: String, homeWins: Boolean?) = Fixtures.Response(
        fixture = Fixtures.Response.Fixture(
            date = null, id = 1, periods = null,
            status = Fixtures.Response.Fixture.Status(elapsed = 90, long = null, short = status),
            timestamp = 0, timezone = null, venue = null,
        ),
        goals = Fixtures.Response.Goals(away = 0, home = 5),
        league = League(round = round),
        score = null,
        teams = Fixtures.Response.Teams(
            away = Fixtures.Response.Teams.Away(id = 2, logo = "", name = "Inter", winner = homeWins?.not()),
            home = Fixtures.Response.Teams.Away(id = 1, logo = "", name = "PSG", winner = homeWins),
        ),
    )

    @Test
    fun `a league season ends with its table's top two`() {
        val table = listOf(standing(2, "Napoli", 76), standing(1, "Inter", 87), standing(3, "Roma", 73))
        val result = standingsResult(Standings(response = listOf(Standings.Response(Standings.Response.League(standings = listOf(table))))))!!
        assertEquals("Inter", result.first.name)
        assertEquals("Napoli", result.second?.name)
        assertEquals(87, result.points)
    }

    @Test
    fun `a cup's winner comes from its played final`() {
        val result = finalResult(final("Final", "FT", homeWins = true))!!
        assertEquals("PSG", result.first.name)
        assertEquals("Inter", result.second?.name)
        assertEquals("5-0", result.finalScore)
    }

    @Test
    fun `the final score is told from the winner's side`() {
        val result = finalResult(final("Final", "PEN", homeWins = false))!!
        assertEquals("Inter", result.first.name)
        assertEquals("0-5 (p)", result.finalScore)
    }

    @Test
    fun `no cup winner before the final is played`() {
        assertNull(finalResult(final("Semi-finals", "FT", homeWins = true)))
        assertNull(finalResult(final("Final", "NS", homeWins = null)))
    }

    @Test
    fun `only the current season that hasn't ended is in progress`() {
        val today = LocalDate.of(2026, 10, 29)
        assertTrue(Leagues.Response.Season(current = true, end = "2027-05-30").isOngoing(today))
        assertFalse(Leagues.Response.Season(current = true, end = "2026-05-30").isOngoing(today))
        assertFalse(Leagues.Response.Season(current = false, end = "2027-05-30").isOngoing(today))
    }
}
