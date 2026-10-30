package com.football.datastore.keys

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object PreferencesKeys {

    val isOnboardingDone = booleanPreferencesKey("onboarding_completed")
    val isSyncDone = booleanPreferencesKey("sync_user_data")
    const val MINIMUM_LEAGUE_SELECTION = "minimum_league_selection"
    const val MINIMUM_TEAM_SELECTION = "minimum_team_selection"
    const val MINIMUM_PLAYER_SELECTION = "minimum_player_selection"
    const val API_FOOTBALL_API_KEY = "API_FOOTBALL_API_KEY"
    const val SYNC_WITH_FIRESTORE = "SYNC_WITH_FIRESTORE"

    //
    const val FORCE_APP_VERSION_CODE = "FORCE_APP_VERSION_CODE"
    const val FLEXIBLE_APP_VERSION_CODE = "FLEXIBLE_APP_VERSION_CODE"
    const val ENABLE_IN_APP_UPDATE = "ENABLE_IN_APP_UPDATE"
    const val IN_APP_UPDATE_TYPE = "IN_APP_UPDATE_TYPE"
    val inAppUpdateType = stringPreferencesKey(IN_APP_UPDATE_TYPE)
    val enableInAppUpdate = booleanPreferencesKey(ENABLE_IN_APP_UPDATE)
    val forceAppVersionCode = longPreferencesKey(FORCE_APP_VERSION_CODE)
    val flexibleAppVersionCode = longPreferencesKey(FLEXIBLE_APP_VERSION_CODE)

    //
    val syncWithFirestore = booleanPreferencesKey(SYNC_WITH_FIRESTORE)
    const val H2H_LISTING_AD_UNIT = "H2H_LISTING_AD_UNIT"
    const val LEAGUES_LISTING_AD_UNIT = "LEAGUES_LISTING_AD_UNIT"
    const val MATCH_LISTING_AD_UNIT = "MATCH_LISTING_AD_UNIT"
    const val MATCH_DETAIL_AD_UNIT = "MATCH_DETAIL_AD_UNIT"
    const val PREDICTION_REWARDED_AD_UNIT = "PREDICTION_REWARDED_AD_UNIT"

    const val HOME_AD_UNIT = "HOME_AD_UNIT"
    const val INTERSTITIAL_AD_UNIT = "INTERSTITIAL_AD_UNIT"
    const val LEAGUE_DETAIL_AD_UNIT = "LEAGUE_DETAIL_AD_UNIT"
    const val TEAM_DETAIL_AD_UNIT = "TEAM_DETAIL_AD_UNIT"
    const val PLAYER_DETAIL_AD_UNIT = "PLAYER_DETAIL_AD_UNIT"
    const val SHORTS_AD_UNIT = "SHORTS_AD_UNIT"
    const val NEWS_LISTING_AD_UNIT = "NEWS_LISTING_AD_UNIT"
    const val BASE_URL = "BASE_URL"
    /**
     * Remote Config: whether the live-match WebSocket connects to the fixtures worker's workers.dev
     * host ("true", the default) or to BASE_URL ("false")
     */
    const val LIVE_SOCKET_USE_WORKERS_DEV = "LIVE_SOCKET_USE_WORKERS_DEV"
    const val SUGGESTED_COUNTRY = "suggested_country"
    const val PRIVACY_POLICY_URL = "PRIVACY_POLICY_URL"
    const val TERMS_USE_URL = "TERMS_USE_URL"
    val LANGUAGE = stringPreferencesKey("language")
    val APP_THEME = stringPreferencesKey("app_theme")
    val appInstallTimeStamp = longPreferencesKey("app_install_time_stamp")

    val appInstallTimeSaved = booleanPreferencesKey("app_install_time_saved")

    val inAppReviewShown = booleanPreferencesKey("in_app_review_shown")

    val notificationEventTriggered = booleanPreferencesKey("notification_event_triggered")
    const val NOTIFICATION_PROMPT_SHOWN = "notification_prompt_shown"

    // Match alerts: default preset per entity ("alert_default_team"...), FCM topics this device is
    // on (comma-separated), and whether the pre-3.1 whole-item topics have been left
    const val ALERT_DEFAULT_PRESET_PREFIX = "alert_default_"
    const val ALERT_SUBSCRIBED_TOPICS = "alert_subscribed_topics"
    const val ALERT_LEGACY_TOPICS_LEFT = "alert_legacy_topics_left"
    /** "true" once the bootstrap API's default teams and leagues were followed (onboarding or later) */
    const val FAVORITES_BOOTSTRAP_APPLIED = "favorites_bootstrap_applied"
    val MATCH_ID = stringPreferencesKey("app_widget_match_id")
    val WIDGET_TYPE = stringPreferencesKey("app_widget_type")
    val MATCH_DATA = stringPreferencesKey("app_widget_data")
    val WIDGET_FETCH_ERROR = booleanPreferencesKey("app_widget_fetch_error")

}