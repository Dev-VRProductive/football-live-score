package com.football.datastore.keys

import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object PreferencesKeys {
    val USER_NAME = stringPreferencesKey("user_name")
    val AGE = intPreferencesKey("age")
    val LEAGUELIST = stringPreferencesKey("leagues_list")

    const val TEAM_INFO = "TEAM_INFO_"
    const val TEAM_SQUAD = "TEAM_SQUAD_"

    const val TIMESTAMP = "_timeStamp"
    const val LEAGUES = "leagues"
    const val MINIMUM_LEAGUE_SELECTION = "minimum_league_selection"
    const val MINIMUM_TEAM_SELECTION = "minimum_team_selection"
    const val MINIMUM_PLAYER_SELECTION = "minimum_player_selection"
    const val SUGGESTED_COUNTRY="suggested_country"
}