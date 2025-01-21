package com.football.common.extensions

import com.football.score.database.model.League
import com.football.score.database.model.Player
import com.football.score.database.model.Team

fun com.football.model.Team.toTeams(isSync: Boolean): Team =
    Team(
        code = code.toStringOrEmpty(),
        country = country.toStringOrEmpty(),
        founded = founded.toIntOrDefault(),
        teamId = id.toIntOrDefault(),
        logo = logo.toStringOrEmpty(),
        name = name.toStringOrEmpty(),
        national = national == true,
        synced = isSync
    )


fun com.football.model.Player.toPlayer(isSync: Boolean): Player =
    Player(
        age = age.toIntOrDefault(),
        playerId = id.toIntOrDefault(),
        name = name.toStringOrEmpty(),
        number = number,
        photo = photo.toStringOrEmpty(),
        position = "",
        synced = isSync
    )

fun com.football.model.League.toLeague(isSync: Boolean): League =
    League(
        leagueId = id.toIntOrDefault(),
        logo = logo.toStringOrEmpty(),
        name = name.toStringOrEmpty(),
        type = "",
        synced = isSync
    )

fun League.toLeague(): com.football.model.League =
    com.football.model.League(
        id = leagueId.toIntOrDefault(),
        logo = logo.toStringOrEmpty(),
        name = name.toStringOrEmpty(),
        type = ""
    )
