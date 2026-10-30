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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

class AnalyticsManagerTest {

    private lateinit var capturedEvents: MutableList<AnalyticsEvent>
    private lateinit var testAnalyticsHelper: AnalyticsHelper
    private lateinit var analyticsManager: AnalyticsManager

    @Before
    fun setUp() {
        capturedEvents = mutableListOf()
        testAnalyticsHelper = object : AnalyticsHelper {
            override fun logEvent(event: AnalyticsEvent) {
                capturedEvents.add(event)
            }
        }
        analyticsManager = AnalyticsManager(testAnalyticsHelper)
    }

    @Test
    fun trackFixtureCardClicked_logsCorrectEventAndParameters() {
        analyticsManager.trackFixtureCardClicked(
            fixtureId = "1034291",
            homeTeam = "Arsenal",
            awayTeam = "Chelsea",
            leagueName = "Premier League",
            matchStatus = "FT",
            sourceScreen = "matches_calendar"
        )

        assertEquals(1, capturedEvents.size)
        val event = capturedEvents.first()
        assertEquals(AnalyticsEvent.Types.FIXTURE_CARD_CLICKED, event.type)

        val params = event.extras.associate { it.key to it.value }
        assertEquals("1034291", params[AnalyticsEvent.ParamKeys.FIXTURE_ID])
        assertEquals("Arsenal", params[AnalyticsEvent.ParamKeys.HOME_TEAM])
        assertEquals("Chelsea", params[AnalyticsEvent.ParamKeys.AWAY_TEAM])
        assertEquals("Premier League", params[AnalyticsEvent.ParamKeys.LEAGUE_NAME])
        assertEquals("FT", params[AnalyticsEvent.ParamKeys.MATCH_STATUS])
        assertEquals("matches_calendar", params[AnalyticsEvent.ParamKeys.SOURCE_SCREEN])
    }

    @Test
    fun trackMatchTabSwitched_logsCorrectEventAndParameters() {
        analyticsManager.trackMatchTabSwitched(
            fixtureId = "1034291",
            fromTab = "events",
            toTab = "stats"
        )

        assertEquals(1, capturedEvents.size)
        val event = capturedEvents.first()
        assertEquals(AnalyticsEvent.Types.MATCH_TAB_SWITCHED, event.type)

        val params = event.extras.associate { it.key to it.value }
        assertEquals("1034291", params[AnalyticsEvent.ParamKeys.FIXTURE_ID])
        assertEquals("events", params[AnalyticsEvent.ParamKeys.FROM_TAB])
        assertEquals("stats", params[AnalyticsEvent.ParamKeys.TO_TAB])
    }

    @Test
    fun trackXgStatsViewed_logsCorrectEventAndParameters() {
        analyticsManager.trackXgStatsViewed(
            fixtureId = "1034291",
            xgHome = 1.85,
            xgAway = 0.92
        )

        assertEquals(1, capturedEvents.size)
        val event = capturedEvents.first()
        assertEquals(AnalyticsEvent.Types.XG_STATS_VIEWED, event.type)

        val params = event.extras.associate { it.key to it.value }
        assertEquals("1034291", params[AnalyticsEvent.ParamKeys.FIXTURE_ID])
        assertEquals("1.85", params[AnalyticsEvent.ParamKeys.XG_HOME])
        assertEquals("0.92", params[AnalyticsEvent.ParamKeys.XG_AWAY])
    }

    @Test
    fun trackShotMapInteracted_logsCorrectEventAndParameters() {
        analyticsManager.trackShotMapInteracted(
            fixtureId = "1034291",
            playerName = "Bukayo Saka",
            shotResult = "Goal",
            xgValue = 0.38
        )

        assertEquals(1, capturedEvents.size)
        val event = capturedEvents.first()
        assertEquals(AnalyticsEvent.Types.SHOT_MAP_INTERACTED, event.type)

        val params = event.extras.associate { it.key to it.value }
        assertEquals("1034291", params[AnalyticsEvent.ParamKeys.FIXTURE_ID])
        assertEquals("Bukayo Saka", params[AnalyticsEvent.ParamKeys.PLAYER_NAME])
        assertEquals("Goal", params[AnalyticsEvent.ParamKeys.SHOT_RESULT])
        assertEquals("0.38", params[AnalyticsEvent.ParamKeys.XG_VALUE])
    }

    @Test
    fun trackPlayerRatingClicked_logsCorrectEventAndParameters() {
        analyticsManager.trackPlayerRatingClicked(
            fixtureId = "1034291",
            playerId = "1100",
            playerName = "Bukayo Saka",
            rating = "8.4"
        )

        assertEquals(1, capturedEvents.size)
        val event = capturedEvents.first()
        assertEquals(AnalyticsEvent.Types.PLAYER_RATING_CLICKED, event.type)

        val params = event.extras.associate { it.key to it.value }
        assertEquals("1034291", params[AnalyticsEvent.ParamKeys.FIXTURE_ID])
        assertEquals("1100", params[AnalyticsEvent.ParamKeys.PLAYER_ID])
        assertEquals("Bukayo Saka", params[AnalyticsEvent.ParamKeys.PLAYER_NAME])
        assertEquals("8.4", params[AnalyticsEvent.ParamKeys.RATING])
    }

    @Test
    fun trackFavoritesLifecycle_logsAddedAndRemoved() {
        analyticsManager.trackFavoriteAdded(
            entityType = "team",
            entityId = "42",
            entityName = "Arsenal",
            sourceScreen = "team_detail"
        )
        analyticsManager.trackFavoriteRemoved(
            entityType = "team",
            entityId = "42",
            entityName = "Arsenal"
        )

        assertEquals(2, capturedEvents.size)
        val addEvent = capturedEvents[0]
        assertEquals(AnalyticsEvent.Types.FAVORITE_ADDED, addEvent.type)
        val addParams = addEvent.extras.associate { it.key to it.value }
        assertEquals("team", addParams[AnalyticsEvent.ParamKeys.ENTITY_TYPE])
        assertEquals("42", addParams[AnalyticsEvent.ParamKeys.ENTITY_ID])
        assertEquals("Arsenal", addParams[AnalyticsEvent.ParamKeys.ENTITY_NAME])
        assertEquals("team_detail", addParams[AnalyticsEvent.ParamKeys.SOURCE_SCREEN])

        val removeEvent = capturedEvents[1]
        assertEquals(AnalyticsEvent.Types.FAVORITE_REMOVED, removeEvent.type)
        val removeParams = removeEvent.extras.associate { it.key to it.value }
        assertEquals("team", removeParams[AnalyticsEvent.ParamKeys.ENTITY_TYPE])
        assertEquals("42", removeParams[AnalyticsEvent.ParamKeys.ENTITY_ID])
        assertEquals("Arsenal", removeParams[AnalyticsEvent.ParamKeys.ENTITY_NAME])
    }

    @Test
    fun trackSearchFlow_logsExecutedAndClicked() {
        analyticsManager.trackSearchExecuted(
            searchQuery = "Madrid",
            resultsCount = 14
        )
        analyticsManager.trackSearchResultClicked(
            searchQuery = "Madrid",
            resultType = "team",
            resultId = "541",
            position = 1
        )

        assertEquals(2, capturedEvents.size)
        val searchEvent = capturedEvents[0]
        assertEquals(AnalyticsEvent.Types.SEARCH_EXECUTED, searchEvent.type)
        val searchParams = searchEvent.extras.associate { it.key to it.value }
        assertEquals("Madrid", searchParams[AnalyticsEvent.ParamKeys.SEARCH_QUERY])
        assertEquals("14", searchParams[AnalyticsEvent.ParamKeys.RESULTS_COUNT])

        val clickEvent = capturedEvents[1]
        assertEquals(AnalyticsEvent.Types.SEARCH_RESULT_CLICKED, clickEvent.type)
        val clickParams = clickEvent.extras.associate { it.key to it.value }
        assertEquals("Madrid", clickParams[AnalyticsEvent.ParamKeys.SEARCH_QUERY])
        assertEquals("team", clickParams[AnalyticsEvent.ParamKeys.RESULT_TYPE])
        assertEquals("541", clickParams[AnalyticsEvent.ParamKeys.ENTITY_ID])
        assertEquals("1", clickParams[AnalyticsEvent.ParamKeys.POSITION])
    }

    @Test
    fun trackNewsArticleRead_logsCorrectEventAndParameters() {
        analyticsManager.trackNewsArticleRead(
            articleId = "art_9918",
            articleTitle = "Transfer Round-up",
            readDurationSeconds = 45,
            scrollDepth = 0.85f
        )

        assertEquals(1, capturedEvents.size)
        val event = capturedEvents.first()
        assertEquals(AnalyticsEvent.Types.NEWS_ARTICLE_READ, event.type)

        val params = event.extras.associate { it.key to it.value }
        assertEquals("art_9918", params[AnalyticsEvent.ParamKeys.ARTICLE_ID])
        assertEquals("Transfer Round-up", params[AnalyticsEvent.ParamKeys.ARTICLE_TITLE])
        assertEquals("45", params[AnalyticsEvent.ParamKeys.READ_DURATION_SECONDS])
        assertEquals("0.85", params[AnalyticsEvent.ParamKeys.SCROLL_DEPTH])
    }

    @Test
    fun trackPollEvents_logsViewedAndVoted() {
        analyticsManager.trackPollViewed(
            pollId = "poll_1034291",
            pollQuestion = "Who will win?",
            fixtureId = "1034291"
        )
        analyticsManager.trackPollOptionVoted(
            pollId = "poll_1034291",
            fixtureId = "1034291",
            selectedOptionId = "home"
        )

        assertEquals(2, capturedEvents.size)
        val viewEvent = capturedEvents[0]
        assertEquals(AnalyticsEvent.Types.POLL_VIEWED, viewEvent.type)
        val viewParams = viewEvent.extras.associate { it.key to it.value }
        assertEquals("poll_1034291", viewParams[AnalyticsEvent.ParamKeys.POLL_ID])
        assertEquals("Who will win?", viewParams[AnalyticsEvent.ParamKeys.POLL_QUESTION])
        assertEquals("1034291", viewParams[AnalyticsEvent.ParamKeys.FIXTURE_ID])

        val voteEvent = capturedEvents[1]
        assertEquals(AnalyticsEvent.Types.POLL_OPTION_VOTED, voteEvent.type)
        val voteParams = voteEvent.extras.associate { it.key to it.value }
        assertEquals("poll_1034291", voteParams[AnalyticsEvent.ParamKeys.POLL_ID])
        assertEquals("1034291", voteParams[AnalyticsEvent.ParamKeys.FIXTURE_ID])
        assertEquals("home", voteParams[AnalyticsEvent.ParamKeys.SELECTED_OPTION_ID])
    }

    @Test
    fun trackNotificationEvents_logsTappedAndSettingsChanged() {
        analyticsManager.trackPushNotificationTapped(
            notificationType = "live_goal",
            fixtureId = "1034291",
            alertType = "goal"
        )
        analyticsManager.trackNotificationSettingsChanged(
            alertType = "match_kickoff",
            isEnabled = true
        )

        assertEquals(2, capturedEvents.size)
        val tapEvent = capturedEvents[0]
        assertEquals(AnalyticsEvent.Types.PUSH_NOTIFICATION_TAPPED, tapEvent.type)
        val tapParams = tapEvent.extras.associate { it.key to it.value }
        assertEquals("live_goal", tapParams[AnalyticsEvent.ParamKeys.NOTIFICATION_TYPE])
        assertEquals("1034291", tapParams[AnalyticsEvent.ParamKeys.FIXTURE_ID])
        assertEquals("goal", tapParams[AnalyticsEvent.ParamKeys.ALERT_TYPE])

        val settingsEvent = capturedEvents[1]
        assertEquals(AnalyticsEvent.Types.NOTIFICATION_SETTINGS_CHANGED, settingsEvent.type)
        val settingsParams = settingsEvent.extras.associate { it.key to it.value }
        assertEquals("match_kickoff", settingsParams[AnalyticsEvent.ParamKeys.ALERT_TYPE])
        assertEquals("true", settingsParams[AnalyticsEvent.ParamKeys.IS_ENABLED])
    }

    @Test
    fun trackSystemTelemetry_logsApiErrorAndOffline() {
        analyticsManager.trackApiErrorEncountered(
            endpoint = "/fixtures/live",
            errorCode = 502,
            errorMessage = "Bad Gateway"
        )
        analyticsManager.trackOfflineModeTriggered(
            currentScreen = "fixtures_live_list"
        )

        assertEquals(2, capturedEvents.size)
        val errorEvent = capturedEvents[0]
        assertEquals(AnalyticsEvent.Types.API_ERROR_ENCOUNTERED, errorEvent.type)
        val errorParams = errorEvent.extras.associate { it.key to it.value }
        assertEquals("/fixtures/live", errorParams[AnalyticsEvent.ParamKeys.ENDPOINT])
        assertEquals("502", errorParams[AnalyticsEvent.ParamKeys.ERROR_CODE])
        assertEquals("Bad Gateway", errorParams[AnalyticsEvent.ParamKeys.ERROR_MESSAGE])

        val offlineEvent = capturedEvents[1]
        assertEquals(AnalyticsEvent.Types.OFFLINE_MODE_TRIGGERED, offlineEvent.type)
        val offlineParams = offlineEvent.extras.associate { it.key to it.value }
        assertEquals("fixtures_live_list", offlineParams[AnalyticsEvent.ParamKeys.CURRENT_SCREEN])
    }
}
