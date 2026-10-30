package com.football.ui.alerts

import com.football.model.alerts.AlertEntity
import com.football.model.alerts.AlertKind
import com.football.model.alerts.AlertPresets
import com.football.model.alerts.AlertSelection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AlertConfirmationTest {
    private val important = setOf(AlertKind.KICKOFF, AlertKind.GOAL, AlertKind.RED_CARD, AlertKind.FULL_TIME)
    private val goalsOnly = setOf(AlertKind.GOAL)

    private fun selection(kinds: Set<AlertKind>, entity: AlertEntity = AlertEntity.TEAM) =
        AlertSelection(entity, "33", kinds, presetId = if (kinds.isEmpty()) AlertPresets.OFF else null)

    @Test
    fun `a follow is confirmed even when the alerts were left as they were`() {
        assertEquals(AlertConfirmation.FOLLOWED, alertConfirmation(true, important, selection(important), notificationsEnabled = true))
    }

    @Test
    fun `opening the sheet from the bell and closing it unchanged says nothing`() {
        assertNull(alertConfirmation(false, important, selection(important), notificationsEnabled = true))
    }

    @Test
    fun `a change made from the bell is confirmed, including turning alerts off`() {
        assertEquals(AlertConfirmation.CHANGED, alertConfirmation(false, important, selection(goalsOnly), notificationsEnabled = true))
        assertEquals(AlertConfirmation.CHANGED, alertConfirmation(false, important, selection(emptySet()), notificationsEnabled = true))
    }

    @Test
    fun `blocked notifications turn the confirmation into a prompt to turn them on`() {
        assertEquals(AlertConfirmation.FOLLOWED_BLOCKED, alertConfirmation(true, important, selection(important), notificationsEnabled = false))
        assertEquals(AlertConfirmation.CHANGED_BLOCKED, alertConfirmation(false, important, selection(goalsOnly), notificationsEnabled = false))
    }

    @Test
    fun `alerts turned off need no prompt even with notifications blocked`() {
        assertEquals(AlertConfirmation.CHANGED, alertConfirmation(false, important, selection(emptySet()), notificationsEnabled = false))
    }

    @Test
    fun `a match followed and then switched off is not confirmed as followed`() {
        val off = selection(emptySet(), AlertEntity.MATCH)
        assertEquals(AlertConfirmation.CHANGED, alertConfirmation(true, important, off, notificationsEnabled = true))
        assertNull(alertConfirmation(true, emptySet(), off, notificationsEnabled = true))
    }
}
