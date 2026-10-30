/*
 * Copyright 2026 The Android Open Source Project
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

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Production-grade telemetry manager providing strongly-typed tracking dispatchers
 * for FootKick (`com.football.score.app`).
 *
 * All methods construct standard [AnalyticsEvent] payloads mapped directly to the
 * central telemetry registry schema (`docs/events-registry.json` and Format Admin).
 */
@Singleton
class AnalyticsManager @Inject constructor(
    private val analyticsHelper: AnalyticsHelper,
) {

    // ==========================================
    // 1. Match & xG Interactions
    // ==========================================

    /**
     * Triggered when a user clicks a fixture card on any match list or calendar surface.
     */
    fun trackFixtureCardClicked(
        fixtureId: String,
        homeTeam: String,
        awayTeam: String,
        leagueName: String,
        matchStatus: String,
        sourceScreen: String,
    ) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.FIXTURE_CARD_CLICKED,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.FIXTURE_ID, fixtureId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.HOME_TEAM, homeTeam),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.AWAY_TEAM, awayTeam),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.LEAGUE_NAME, leagueName),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.MATCH_STATUS, matchStatus),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.SOURCE_SCREEN, sourceScreen),
                ),
            )
        )
    }

    /**
     * Triggered when a user navigates between tabs in Match Details.
     */
    fun trackMatchTabSwitched(
        fixtureId: String,
        fromTab: String,
        toTab: String,
    ) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.MATCH_TAB_SWITCHED,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.FIXTURE_ID, fixtureId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.FROM_TAB, fromTab),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.TO_TAB, toTab),
                ),
            )
        )
    }

    /**
     * Triggered when a user views expected goals (xG) statistics inside match details.
     */
    fun trackXgStatsViewed(
        fixtureId: String,
        xgHome: Double,
        xgAway: Double,
    ) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.XG_STATS_VIEWED,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.FIXTURE_ID, fixtureId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.XG_HOME, xgHome.toString()),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.XG_AWAY, xgAway.toString()),
                ),
            )
        )
    }

    /**
     * Triggered when a user inspects a shot or trajectory on the match shot map.
     */
    fun trackShotMapInteracted(
        fixtureId: String,
        playerName: String,
        shotResult: String,
        xgValue: Double,
    ) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.SHOT_MAP_INTERACTED,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.FIXTURE_ID, fixtureId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.PLAYER_NAME, playerName),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.SHOT_RESULT, shotResult),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.XG_VALUE, xgValue.toString()),
                ),
            )
        )
    }

    /**
     * Triggered when a user clicks on a player rating badge in the lineup or player statistics.
     */
    fun trackPlayerRatingClicked(
        fixtureId: String,
        playerId: String,
        playerName: String,
        rating: String,
    ) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.PLAYER_RATING_CLICKED,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.FIXTURE_ID, fixtureId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.PLAYER_ID, playerId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.PLAYER_NAME, playerName),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.RATING, rating),
                ),
            )
        )
    }

    // ==========================================
    // 2. Favorites, Search & News
    // ==========================================

    /**
     * Triggered when a user adds a team, player, or league to their favorites.
     */
    fun trackFavoriteAdded(
        entityType: String,
        entityId: String,
        entityName: String,
        sourceScreen: String,
    ) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.FAVORITE_ADDED,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ENTITY_TYPE, entityType),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ENTITY_ID, entityId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ENTITY_NAME, entityName),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.SOURCE_SCREEN, sourceScreen),
                ),
            )
        )
    }

    /**
     * Triggered when a user removes a team, player, or league from their favorites.
     */
    fun trackFavoriteRemoved(
        entityType: String,
        entityId: String,
        entityName: String,
    ) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.FAVORITE_REMOVED,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ENTITY_TYPE, entityType),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ENTITY_ID, entityId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ENTITY_NAME, entityName),
                ),
            )
        )
    }

    /**
     * Triggered when a user executes a search query.
     */
    fun trackSearchExecuted(
        searchQuery: String,
        resultsCount: Int,
    ) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.SEARCH_EXECUTED,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.SEARCH_QUERY, searchQuery),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.RESULTS_COUNT, resultsCount.toString()),
                ),
            )
        )
    }

    /**
     * Triggered when a user clicks on a search result item.
     */
    fun trackSearchResultClicked(
        searchQuery: String,
        resultType: String,
        resultId: String,
        position: Int,
    ) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.SEARCH_RESULT_CLICKED,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.SEARCH_QUERY, searchQuery),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.RESULT_TYPE, resultType),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ENTITY_ID, resultId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.POSITION, position.toString()),
                ),
            )
        )
    }

    /**
     * Triggered when a user finishes reading a news article or scrolls through it.
     */
    fun trackNewsArticleRead(
        articleId: String,
        articleTitle: String,
        readDurationSeconds: Long,
        scrollDepth: Float,
    ) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.NEWS_ARTICLE_READ,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ARTICLE_ID, articleId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ARTICLE_TITLE, articleTitle),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.READ_DURATION_SECONDS, readDurationSeconds.toString()),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.SCROLL_DEPTH, "%.2f".format(scrollDepth)),
                ),
            )
        )
    }

    // ==========================================
    // 3. Match Polls & Notifications
    // ==========================================

    /**
     * Triggered when a match poll card is displayed to the user.
     */
    fun trackPollViewed(
        pollId: String,
        pollQuestion: String,
        fixtureId: String,
    ) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.POLL_VIEWED,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.POLL_ID, pollId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.POLL_QUESTION, pollQuestion),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.FIXTURE_ID, fixtureId),
                ),
            )
        )
    }

    /**
     * Triggered when a user submits a vote on a match prediction poll.
     */
    fun trackPollOptionVoted(
        pollId: String,
        fixtureId: String,
        selectedOptionId: String,
    ) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.POLL_OPTION_VOTED,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.POLL_ID, pollId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.FIXTURE_ID, fixtureId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.SELECTED_OPTION_ID, selectedOptionId),
                ),
            )
        )
    }

    /**
     * Triggered when the user taps on a push notification in the system shade.
     * [alertType] is the push's `alertKind` (goal, red_card, kickoff, fulltime...), or "unknown"
     * for pushes from servers that don't send one.
     */
    fun trackPushNotificationTapped(
        notificationType: String,
        fixtureId: String,
        alertType: String,
    ) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.PUSH_NOTIFICATION_TAPPED,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.NOTIFICATION_TYPE, notificationType),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.FIXTURE_ID, fixtureId),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ALERT_TYPE, alertType),
                ),
            )
        )
    }

    /**
     * Triggered when notification settings or permissions are modified.
     */
    fun trackNotificationSettingsChanged(
        alertType: String,
        isEnabled: Boolean,
    ) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.NOTIFICATION_SETTINGS_CHANGED,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ALERT_TYPE, alertType),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.IS_ENABLED, isEnabled.toString()),
                ),
            )
        )
    }

    // ==========================================
    // 4. Network & System Telemetry
    // ==========================================

    /**
     * Triggered when an API network or HTTP error is encountered.
     */
    fun trackApiErrorEncountered(
        endpoint: String,
        errorCode: Int,
        errorMessage: String,
    ) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.API_ERROR_ENCOUNTERED,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ENDPOINT, endpoint),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ERROR_CODE, errorCode.toString()),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.ERROR_MESSAGE, errorMessage),
                ),
            )
        )
    }

    /**
     * Triggered when offline mode is activated due to loss of network connectivity.
     */
    fun trackOfflineModeTriggered(
        currentScreen: String,
    ) {
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.OFFLINE_MODE_TRIGGERED,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.CURRENT_SCREEN, currentScreen),
                ),
            )
        )
    }
}
