package com.football.common.extensions

import com.football.model.PlayerStatistics
import com.football.score.database.model.League
import com.football.score.database.model.Player
import com.football.score.database.model.Team

fun com.football.model.Team.toTeams(): Team =
    Team(
        code = code.toStringOrEmpty(),
        country = country.toStringOrEmpty(),
        founded = founded.toIntOrDefault(),
        teamId = id.toIntOrDefault(),
        logo = logo.toStringOrEmpty(),
        name = name.toStringOrEmpty(),
        national = national ?: false
    )


fun com.football.model.Player.toPlayer(): Player =
    Player(
        age = age.toIntOrDefault(),
        playerId = id.toIntOrDefault(),
        name = name.toStringOrEmpty(),
        number = 0,
        photo = photo.toStringOrEmpty(),
        position = ""
    )

fun com.football.model.League.toLeague(): League =
    League(
        leagueId = id.toIntOrDefault(),
        logo = logo.toStringOrEmpty(),
        name = name.toStringOrEmpty(),
        type = ""
    )

fun League.toLeague(): com.football.model.League =
    com.football.model.League(
        id = leagueId.toIntOrDefault(),
        logo = logo.toStringOrEmpty(),
        name = name.toStringOrEmpty(),
        type = ""
    )
