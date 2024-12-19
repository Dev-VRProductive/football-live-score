package com.football.common.extensions

import com.football.model.Leagues
import com.football.model.PlayerProfile
import com.football.model.Teams
import com.football.score.database.model.League
import com.football.score.database.model.Player
import com.football.score.database.model.Team

fun Teams.Response.Team.toTeams(): Team =
    Team(
        code = code.toStringOrEmpty(),
        country = country.toStringOrEmpty(),
        founded = founded.toIntOrDefault(),
        teamId = id.toIntOrDefault(),
        logo = logo.toStringOrEmpty(),
        name = name.toStringOrEmpty(),
        national = national ?: false
    )


fun PlayerProfile.Response.Player.toPlayer(): Player =
    Player(
        age = age.toIntOrDefault(),
        playerId = id.toIntOrDefault(),
        name = name.toStringOrEmpty(),
        number = number.toIntOrDefault(),
        photo = photo.toStringOrEmpty(),
        position = position.toStringOrEmpty()
    )

fun Leagues.Response.League.toLeague(): League =
    League(
        leagueId = id.toIntOrDefault(),
        logo = logo.toStringOrEmpty(),
        name = name.toStringOrEmpty(),
        type = type.toStringOrEmpty()
    )


