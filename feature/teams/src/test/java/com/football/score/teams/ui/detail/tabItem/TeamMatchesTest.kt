package com.football.score.teams.ui.detail.tabItem

import com.football.model.Fixtures
import org.junit.Test
import org.junit.Assert.assertEquals

class TeamMatchesTest {

    private fun match(id: Int, timestamp: Long, status: String) = Fixtures.Response(
        fixture = Fixtures.Response.Fixture(
            date = null, id = id, periods = null,
            status = Fixtures.Response.Fixture.Status(elapsed = null, long = null, short = status),
            timestamp = timestamp, timezone = null, venue = null,
        ),
        goals = null, league = null, score = null, teams = null,
    )

    @Test
    fun `played and live matches are recent, oldest first, the rest are upcoming in date order`() {
        val split = splitTeamMatches(
            listOf(
                match(5, 500, "NS"),
                match(2, 200, "FT"),
                match(3, 300, "2H"),
                match(1, 100, "PEN"),
                match(4, 400, "PST"),
            )
        )
        assertEquals(listOf(1, 2, 3), split.recent.map { it.fixture?.id })
        assertEquals(listOf(4, 5), split.upcoming.map { it.fixture?.id })
    }

    @Test
    fun `cancelled and to-be-decided matches never count as played`() {
        val split = splitTeamMatches(listOf(match(1, 100, "CANC"), match(2, 200, "TBD")))
        assertEquals(emptyList<Fixtures.Response>(), split.recent)
        assertEquals(2, split.upcoming.size)
    }
}
