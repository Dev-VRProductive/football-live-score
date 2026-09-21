package com.football.model

interface ApiQuery {
    fun toMap(): HashMap<String, Any>
}

data class FixtureQuery(
    val id: Int? = null,
    val leagueId: Int? = null,
    val season: Int? = null,
    val teamId: Int? = null,
    val date: String? = null,
    // Only reformats fixture.date's offset in the response; has no effect on which fixture is
    // matched by id, and fixture.timestamp is zone-independent regardless. Omit when querying by
    // id — API-Football's own docs only pass it alongside date-range/list queries.
    val timezone: String? = null,
    val status: String? = null,
    val search: String? = null,
    val from: String? = null,
    val to: String? = null,
    val last: Int? = null,
    val next: Int? = null,
    val live: String? = null
) : ApiQuery {
    override fun toMap(): HashMap<String, Any> {
        val map = HashMap<String, Any>()
        id?.let { map["id"] = it }
        leagueId?.let { map["league"] = it }
        season?.let { map["season"] = it }
        teamId?.let { map["team"] = it }
        date?.let { map["date"] = it }
        timezone?.let { map["timezone"] = it }
        status?.let { map["status"] = it }
        search?.let { map["search"] = it }
        from?.let { map["from"] = it }
        to?.let { map["to"] = it }
        last?.let { map["last"] = it }
        next?.let { map["next"] = it }
        live?.let { map["live"] = it }
        return map
    }
}

data class TeamQuery(
    val id: Int? = null,
    val name: String? = null,
    val country: String? = null,
    val search: String? = null,
    val leagueId: Int? = null,
    val season: Int? = null,
    val page: Int? = null
) : ApiQuery {
    override fun toMap(): HashMap<String, Any> {
        val map = HashMap<String, Any>()
        id?.let { map["id"] = it }
        name?.let { map["name"] = it }
        country?.let { map["country"] = it }
        search?.let { map["search"] = it }
        leagueId?.let { map["league"] = it }
        season?.let { map["season"] = it }
        page?.let { map["page"] = it }
        return map
    }
}

data class PlayerQuery(
    val id: Int? = null,
    val teamId: Int? = null,
    val leagueId: Int? = null,
    val season: Int? = null,
    val search: String? = null,
    val page: Int? = null
) : ApiQuery {
    override fun toMap(): HashMap<String, Any> {
        val map = HashMap<String, Any>()
        id?.let { map["id"] = it }
        teamId?.let { map["team"] = it }
        leagueId?.let { map["league"] = it }
        season?.let { map["season"] = it }
        search?.let { map["search"] = it }
        page?.let { map["page"] = it }
        return map
    }
}

data class StandingQuery(
    val leagueId: Int,
    val season: Int
) : ApiQuery {
    override fun toMap(): HashMap<String, Any> {
        val map = HashMap<String, Any>()
        map["league"] = leagueId
        map["season"] = season
        return map
    }
}

data class TransferQuery(
    val player: Int? = null,
    val team: Int? = null
) : ApiQuery {
    override fun toMap(): HashMap<String, Any> {
        val map = HashMap<String, Any>()
        player?.let { map["player"] = it }
        team?.let { map["team"] = it }
        return map
    }
}

data class H2HQuery(
    val h2h: String, // "id-id"
    val date: String? = null,
    val leagueId: Int? = null,
    val season: Int? = null,
    val timezone: String? = null
) : ApiQuery {
    override fun toMap(): HashMap<String, Any> {
        val map = HashMap<String, Any>()
        map["h2h"] = h2h
        date?.let { map["date"] = it }
        leagueId?.let { map["league"] = it }
        season?.let { map["season"] = it }
        timezone?.let { map["timezone"] = it }
        return map
    }
}

data class VenueQuery(
    val id: Int? = null,
    val name: String? = null,
    val city: String? = null,
    val country: String? = null,
    val search: String? = null
) : ApiQuery {
    override fun toMap(): HashMap<String, Any> {
        val map = HashMap<String, Any>()
        id?.let { map["id"] = it }
        name?.let { map["name"] = it }
        city?.let { map["city"] = it }
        country?.let { map["country"] = it }
        search?.let { map["search"] = it }
        return map
    }
}

data class LeagueQuery(
    val id: Int? = null,
    val name: String? = null,
    val country: String? = null,
    val code: String? = null,
    val season: Int? = null,
    val teamId: Int? = null,
    val type: String? = null,
    val current: String? = null, // "true" or "false"
    val search: String? = null,
    val last: Int? = null
) : ApiQuery {
    override fun toMap(): HashMap<String, Any> {
        val map = HashMap<String, Any>()
        id?.let { map["id"] = it }
        name?.let { map["name"] = it }
        country?.let { map["country"] = it }
        code?.let { map["code"] = it }
        season?.let { map["season"] = it }
        teamId?.let { map["team"] = it }
        type?.let { map["type"] = it }
        current?.let { map["current"] = it }
        search?.let { map["search"] = it }
        last?.let { map["last"] = it }
        return map
    }
}

data class NewsQuery(
    val language: String? = null,
    val limit: Int? = 20,
    val cursor: String? = null
) : ApiQuery {
    override fun toMap(): HashMap<String, Any> {
        val map = HashMap<String, Any>()
        language?.let { map["language"] = it }
        limit?.let { map["limit"] = it }
        cursor?.let { map["cursor"] = it }
        return map
    }
}

data class OddsQuery(
    val fixtureId: Int,
    val bookmaker: Int? = null,
    val bet: Int? = null
) : ApiQuery {
    override fun toMap(): HashMap<String, Any> {
        val map = HashMap<String, Any>()
        map["fixture"] = fixtureId
        bookmaker?.let { map["bookmaker"] = it }
        bet?.let { map["bet"] = it }
        return map
    }
}

data class TrophyQuery(
    val player: Int? = null,
    val team: Int? = null
) : ApiQuery {
    override fun toMap(): HashMap<String, Any> {
        val map = HashMap<String, Any>()
        player?.let { map["player"] = it }
        team?.let { map["team"] = it }
        return map
    }
}
