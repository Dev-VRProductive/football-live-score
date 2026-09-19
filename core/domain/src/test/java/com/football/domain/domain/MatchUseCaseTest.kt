package com.football.domain.domain

import com.football.common.MatchItem
import com.football.common.R
import com.football.domain.fake.FakeDataStoreRepository
import com.football.domain.fake.FakeFavoriteRepository
import com.football.domain.fake.FakeMatchRepository
import com.football.domain.fake.FakePollRepository
import com.football.model.FixtureDetail
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MatchUseCaseTest {

    private lateinit var matchUseCase: MatchUseCase

    @Before
    fun setup() {
        matchUseCase = MatchUseCase(
            matchRepository = FakeMatchRepository(),
            favoriteRepository = FakeFavoriteRepository(),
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
}
