package com.football.score.app.notifications

import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationChannelsTest {

    @Test
    fun channelFor_routesEveryKindTheServerSends() {
        assertEquals(NotificationChannels.MATCH_STATUS, NotificationChannels.channelFor("kickoff", "match_start", "match"))
        assertEquals(NotificationChannels.GOALS, NotificationChannels.channelFor("goal", "Goal", "match"))
        assertEquals(NotificationChannels.GOALS, NotificationChannels.channelFor("goal_disallowed", "Var", "match"))
        assertEquals(NotificationChannels.CARDS, NotificationChannels.channelFor("red_card", "Card", "match"))
        assertEquals(NotificationChannels.MATCH_STATUS, NotificationChannels.channelFor("fulltime", "fulltime", "match"))
    }

    @Test
    fun channelFor_routesPlannedKinds() {
        assertEquals(NotificationChannels.LINEUPS, NotificationChannels.channelFor("lineup", null, "match"))
        assertEquals(NotificationChannels.MATCH_EVENTS, NotificationChannels.channelFor("yellow", null, "match"))
        assertEquals(NotificationChannels.MATCH_EVENTS, NotificationChannels.channelFor("sub", null, "match"))
        assertEquals(NotificationChannels.PLAYERS, NotificationChannels.channelFor("p_goal", null, "match"))
        assertEquals(NotificationChannels.MATCH_STATUS, NotificationChannels.channelFor("reminder", null, "match"))
    }

    @Test
    fun channelFor_fallsBackToLegacyFieldsWithoutAlertKind() {
        assertEquals(NotificationChannels.GOALS, NotificationChannels.channelFor(null, "Goal", "match"))
        assertEquals(NotificationChannels.MATCH_EVENTS, NotificationChannels.channelFor(null, "subst", "match"))
        assertEquals(NotificationChannels.MATCH_STATUS, NotificationChannels.channelFor(null, "schedule", "fixture"))
        assertEquals(NotificationChannels.MATCH_STATUS, NotificationChannels.channelFor(null, null, "match"))
        assertEquals(NotificationChannels.NEWS, NotificationChannels.channelFor(null, null, "general"))
        assertEquals(NotificationChannels.NEWS, NotificationChannels.channelFor(null, null, null))
    }

    @Test
    fun channelFor_sendsUnknownKindsToTheirLegacyChannel() {
        assertEquals(NotificationChannels.GOALS, NotificationChannels.channelFor("something_new", "Goal", "match"))
    }
}
