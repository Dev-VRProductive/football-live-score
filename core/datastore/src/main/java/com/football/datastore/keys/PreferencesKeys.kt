package com.football.datastore.keys

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object PreferencesKeys {

    val isOnboardingDone= booleanPreferencesKey("onboarding_completed")
    const val MINIMUM_LEAGUE_SELECTION = "minimum_league_selection"
    const val MINIMUM_TEAM_SELECTION = "minimum_team_selection"
    const val MINIMUM_PLAYER_SELECTION = "minimum_player_selection"
    const val SUGGESTED_COUNTRY="suggested_country"
    val LANGUAGE = stringPreferencesKey("language")
    val APP_THEME = stringPreferencesKey("app_theme")
}