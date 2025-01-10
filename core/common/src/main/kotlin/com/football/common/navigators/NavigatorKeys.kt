package com.football.common.navigators

const val LEAGUE_ROUTE = "league_route"
const val BASE_TEAM_DETAILS = "team_detail"
const val BASE_MATCHES_DETAILS = "match_detail"
const val BASE_PLAYER_DETAILS = "player_detail"

const val BASE_LEAGUE_DETAILS = "league_detail"

const val TEAM_DETAIL = "$BASE_TEAM_DETAILS/{teamId}/{teamName}/{logo}"
const val TEAM_PLAYER = "$BASE_PLAYER_DETAILS/{playerId}/{playerName}/{teamName}/{playerImage}"

const val MATCHES_ROUTE = "matches_route"
const val HOME = "home"
const val LEAGUE_ONBOARDING = "league_onboarding"
const val TEAM_ONBOARDING = "team_onboarding"
const val PLAYER_ONBOARDING = "player_onboarding"
const val MATCH_DETAIL =
    "$BASE_MATCHES_DETAILS/{matchId}/{team1Name}/{team1Logo}/{team2Name}/{team2Logo}"
const val LEAGUE_DETAIL = "$BASE_LEAGUE_DETAILS/{leagueId}/{name}/{logo}"

const val BASE_SEARCH = "search"
const val SEARCH = "$BASE_SEARCH/{type}"
