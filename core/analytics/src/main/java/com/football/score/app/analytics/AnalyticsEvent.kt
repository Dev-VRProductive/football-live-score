/*
 * Copyright 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.football.analytics

/**
 * Represents an analytics event.
 *
 * @param type - the event type. Wherever possible use one of the standard
 * event `Types`, however, if there is no suitable event type already defined, a custom event can be
 * defined as long as it is configured in your backend analytics system (for example, by creating a
 * Firebase Analytics custom event).
 *
 * @param extras - list of parameters which supply additional context to the event. See `Param`.
 */
data class AnalyticsEvent(
    val type: String,
    val extras: List<Param> = emptyList(),
) {
    // Standard analytics types.
    class Types {
        companion object {
            const val SCREEN_VIEW = "f11_screen_view" // (extras: SCREEN_NAME)
            const val SCREEN_TAB = "f11_tab" // (extras: SCREEN_NAME)
            const val SEARCH_TYPE = "f11_use_search" // (extras: SCREEN_NAME)
            const val FAV_ACTION = "f11_favorite"
            const val ERROR_REPORT = "f11_error_report"
            const val MORE_INTERACTION = "f11_more_interaction"
            const val COMMON_ACTION = "f11_common_action"
            const val ENABLE_NOTIFICATIONS = "f11_enable_notifications"
            const val F11_REFERRAL = "f11_install_referrer_received"
            const val VIDEO_ACTION = "f11_video_action"
            const val POLL_ACTION = "f11_poll_action"

            // Match & xG Interactions
            const val FIXTURE_CARD_CLICKED = "fixture_card_clicked"
            const val MATCH_TAB_SWITCHED = "match_tab_switched"
            const val XG_STATS_VIEWED = "xg_stats_viewed"
            const val SHOT_MAP_INTERACTED = "shot_map_interacted"
            const val PLAYER_RATING_CLICKED = "player_rating_clicked"

            // Favorites, Search & News
            const val FAVORITE_ADDED = "favorite_added"
            const val FAVORITE_REMOVED = "favorite_removed"
            const val SEARCH_EXECUTED = "search_executed"
            const val SEARCH_RESULT_CLICKED = "search_result_clicked"
            const val NEWS_ARTICLE_READ = "news_article_read"

            // Match Polls & Notifications
            const val POLL_VIEWED = "poll_viewed"
            const val POLL_OPTION_VOTED = "poll_option_voted"
            const val PUSH_NOTIFICATION_TAPPED = "push_notification_tapped"
            const val NOTIFICATION_SETTINGS_CHANGED = "notification_settings_changed"

            // Network & System Telemetry
            const val API_ERROR_ENCOUNTERED = "api_error_encountered"
            const val OFFLINE_MODE_TRIGGERED = "offline_mode_triggered"
        }
    }

    /**
     * A key-value pair used to supply extra context to an analytics event.
     *
     * @param key - the parameter key. Wherever possible use one of the standard `ParamKeys`,
     * however, if no suitable key is available you can define your own as long as it is configured
     * in your backend analytics system (for example, by creating a Firebase Analytics custom
     * parameter).
     *
     * @param value - the parameter value.
     */
    data class Param(val key: String, val value: String)

    // Standard parameter keys.
    class ParamKeys {
        companion object {
            const val SCREEN_NAME = "f11_screen_name"
            const val SEARCH_TYPE = "type"
            const val FAV_TYPE = "type"
            const val ACTION = "action"
            const val FAV_ITEMS = "favourite_items"
            const val THEME = "theme"
            const val LANGUAGE = "language"
            const val UTM_SOURCE = "utm_source"
            const val UTM_MEDIUM = "utm_medium"
            const val UTM_CAMPAIGN = "utm_campaign"
            const val PIN_MATCH = "pin_match"
            const val VIDEO_ID = "video_id"
            const val VIDEO_TITLE = "video_title"
            const val POLL_ID = "poll_id"
            const val VOTE_OPTION = "vote_option"
            const val MATCH_ID = "match_id"

            // Match & xG Parameters
            const val FIXTURE_ID = "fixture_id"
            const val HOME_TEAM = "home_team"
            const val AWAY_TEAM = "away_team"
            const val LEAGUE_NAME = "league_name"
            const val MATCH_STATUS = "match_status"
            const val SOURCE_SCREEN = "source_screen"
            const val FROM_TAB = "from_tab"
            const val TO_TAB = "to_tab"
            const val XG_HOME = "xg_home"
            const val XG_AWAY = "xg_away"
            const val PLAYER_NAME = "player_name"
            const val SHOT_RESULT = "shot_result"
            const val XG_VALUE = "xg_value"
            const val PLAYER_ID = "player_id"
            const val RATING = "rating"

            // Favorites, Search & News Parameters
            const val ENTITY_TYPE = "entity_type"
            const val ENTITY_ID = "entity_id"
            const val ENTITY_NAME = "entity_name"
            const val SEARCH_QUERY = "search_query"
            const val RESULTS_COUNT = "results_count"
            const val RESULT_TYPE = "result_type"
            const val POSITION = "position"
            const val ARTICLE_ID = "article_id"
            const val ARTICLE_TITLE = "article_title"
            const val READ_DURATION_SECONDS = "read_duration_seconds"
            const val SCROLL_DEPTH = "scroll_depth"

            // Polls & Notifications Parameters
            const val POLL_QUESTION = "poll_question"
            const val SELECTED_OPTION_ID = "selected_option_id"
            const val NOTIFICATION_TYPE = "notification_type"
            const val ALERT_TYPE = "alert_type"
            const val IS_ENABLED = "is_enabled"

            // Network & System Parameters
            const val ENDPOINT = "endpoint"
            const val ERROR_CODE = "error_code"
            const val ERROR_MESSAGE = "error_message"
            const val CURRENT_SCREEN = "current_screen"
        }
    }

    class Action {
        companion object {
            const val CHANGE_THEME = "change_theme"
            const val SELECT_LANGUAGE = "select_language"
            const val SHARE_FEEDBACK = "share_feedback"
            const val SHARE_APP = "share_app"
            const val RATING_REVIEW = "rating_review"
            const val PRIVACY_POLICY = "open_privacy_policy"
            const val TERMS_OF_USE = "open_terms_of_use"
            const val LANGUAGE = "open_language"
            const val THEME = "open_change_theme"
            const val MATCH_CALENDAR = "open_match_calendar"
            const val SEARCH_ITEM = "open_search"
            const val SKIP_ONBOARDING = "skip_onboarding"
            const val LIVE = "match_live"
            const val APP_WIDGET = " app_widget"
            const val APP_WIDGET_SELECTED = "app_widget_selected"
            const val SHARE_PREDICTION = "share_prediction"
            const val VIDEO_PLAY = "video_play"
            const val VIDEO_PAUSE = "video_pause"
            const val VIDEO_COMPLETE = "video_complete"
            const val VIDEO_ERROR = "video_error"
            const val POLL_VOTE = "poll_vote"
            const val POLL_SKIP = "poll_skip"
            const val POLL_VIEW = "poll_view"
            const val SHARE_MATCH = "share_match"

        }
    }


    class FavoriteType {
        companion object {
            const val LEAGUE = "league"
            const val TEAM = "team"
            const val PLAYER = "player"
        }
    }

    class TabName {
        companion object {
            const val INSIGHTS = "insights"
            const val H2H = "h2h"
            const val EVENTS = "events"
            const val MATCHES = "matches"
            const val TABLE = "table"
            const val STATS = "stats"
            const val TRANSFERS = "transfers"
            const val SQUAD = "squad"
            const val PLAYERS = "players"
            const val PROFILE = "profile"
            const val INJURIES = "injuries"
            const val PREDICTIONS = "predictions"
            const val LINEUPS = "lineups"
            const val PLAYER_STATS = "player_stats"
            const val ODDS = "odds"
            const val TROPHIES = "trophies"
            const val NEWS = "news"
            const val VIDEOS = "videos"
            const val SHORTS = "shorts"
        }
    }
}
