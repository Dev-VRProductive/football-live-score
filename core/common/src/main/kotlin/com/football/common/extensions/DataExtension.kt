package com.football.common.extensions

import com.football.score.database.model.League
import com.football.score.database.model.Player
import com.football.score.database.model.Team

fun com.football.model.Team.toTeams(isSync: Boolean): Team =
    Team(
        code = code.toStringOrEmpty(),
        country = country.toStringOrEmpty(),
        founded = founded.toIntOrDefault(),
        id = id.toIntOrDefault(),
        logo = logo.toStringOrEmpty(),
        name = name.toStringOrEmpty(),
        national = national == true,
        synced = isSync
    )

fun Team.toTeams(): com.football.model.Team =
    com.football.model.Team(
        code = code.toStringOrEmpty(),
        country = country.toStringOrEmpty(),
        founded = founded.toIntOrDefault(),
        id = id.toIntOrDefault(),
        logo = logo.toStringOrEmpty(),
        name = name.toStringOrEmpty(),
        national = national == true,
    )


fun com.football.model.Player.toPlayer(isSync: Boolean): Player =
    Player(
        age = age.toIntOrDefault(),
        id = id.toIntOrDefault(),
        name = name.toStringOrEmpty(),
        number = number,
        photo = photo.toStringOrEmpty(),
        position = position.toStringOrEmpty(),
        synced = isSync
    )

fun Player.toPlayer(): com.football.model.Player =
    com.football.model.Player(
        age = age.toIntOrDefault(),
        id = id.toIntOrDefault(),
        name = name.toStringOrEmpty(),
        number = number,
        photo = photo.toStringOrEmpty(),
        position = position.toStringOrEmpty(),
    )

fun com.football.model.League.toLeague(isSync: Boolean): League =
    League(
        id = id.toIntOrDefault(),
        logo = logo.toStringOrEmpty(),
        name = name.toStringOrEmpty(),
        type = type.toStringOrEmpty(),
        synced = isSync
    )

fun League.toLeague(): com.football.model.League =
    com.football.model.League(
        id = id.toIntOrDefault(),
        logo = logo.toStringOrEmpty(),
        name = name.toStringOrEmpty(),
        type = type.toStringOrEmpty()
    )
