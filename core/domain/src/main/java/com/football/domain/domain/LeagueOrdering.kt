package com.football.domain.domain

import com.football.model.Leagues
import com.football.model.ListItem

// API-Football league ids. The big five and the European cups lead for every user.
private val TOP_LEAGUE_IDS = listOf(39, 140, 135, 78, 61, 2, 3, 848, 1)

// Widely followed elsewhere; listed after the user's own country's competitions.
private val NOTABLE_LEAGUE_IDS =
    listOf(307, 253, 71, 128, 88, 94, 203, 13, 262, 323, 45, 143, 5, 4, 9, 15)

/** Top leagues, then the user's country, then other notable leagues, then the rest by id. */
internal fun List<Leagues.Response>.sortedForDisplay(countryCode: String): List<Leagues.Response> =
    sortedWith(compareBy({ it.displayRank(countryCode) }, { it.league?.id ?: Int.MAX_VALUE }))

/** API-Football's own name for a country ("USA" for "US"), taken from its league data. */
internal fun List<ListItem>.countryNameFor(countryCode: String): String? =
    filterIsInstance<Leagues.Response>()
        .firstOrNull { it.country?.code.isCountry(countryCode) }
        ?.country?.name

private fun Leagues.Response.displayRank(countryCode: String): Int {
    val id = league?.id ?: return Int.MAX_VALUE
    val top = TOP_LEAGUE_IDS.indexOf(id)
    if (top >= 0) return top
    if (country?.code.isCountry(countryCode)) return TOP_LEAGUE_IDS.size
    val notable = NOTABLE_LEAGUE_IDS.indexOf(id)
    if (notable >= 0) return TOP_LEAGUE_IDS.size + 1 + notable
    return Int.MAX_VALUE
}

// Also matches sub-national codes, so "GB" matches "GB-ENG".
private fun String?.isCountry(countryCode: String): Boolean =
    !isNullOrEmpty() && countryCode.isNotEmpty() &&
        (equals(countryCode, ignoreCase = true) || startsWith("$countryCode-", ignoreCase = true))
