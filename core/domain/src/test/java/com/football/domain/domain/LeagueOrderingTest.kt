package com.football.domain.domain

import com.football.model.League
import com.football.model.Leagues
import com.football.model.ListItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LeagueOrderingTest {

    private fun league(id: Int, code: String?, country: String) = Leagues.Response(
        country = Leagues.Response.Country(code = code, name = country),
        league = League(id = id),
    )

    @Test
    fun `top leagues lead, then the user's country, then notable leagues, then the rest`() {
        val shuffled = listOf(
            league(504, "SA", "Saudi-Arabia"),
            league(253, "US", "USA"),
            league(149, null, "World"),
            league(307, "SA", "Saudi-Arabia"),
            league(140, "ES", "Spain"),
            league(2, null, "World"),
            league(39, "GB-ENG", "England"),
            league(30, null, "World"),
        )

        val ids = shuffled.sortedForDisplay("SA").map { it.league?.id }

        // Saudi Pro League (307) is notable too, but the user's own country ranks first.
        assertEquals(listOf(39, 140, 2, 307, 504, 253, 30, 149), ids)
    }

    @Test
    fun `without a matching country the notable leagues follow the top ones`() {
        val ids = listOf(league(30, null, "World"), league(253, "US", "USA"), league(61, "FR", "France"))
            .sortedForDisplay("")
            .map { it.league?.id }

        assertEquals(listOf(61, 253, 30), ids)
    }

    @Test
    fun `country name comes from league data, including UK sub-national codes`() {
        val leagues: List<ListItem> = listOf(
            league(2, null, "World"),
            league(39, "GB-ENG", "England"),
            league(253, "US", "USA"),
        )

        assertEquals("USA", leagues.countryNameFor("US"))
        assertEquals("England", leagues.countryNameFor("GB"))
        assertNull(leagues.countryNameFor("IN"))
        assertNull(leagues.countryNameFor(""))
    }
}
