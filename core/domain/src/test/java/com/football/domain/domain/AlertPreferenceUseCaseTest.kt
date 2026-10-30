package com.football.domain.domain

import com.football.domain.repository.AlertPreferenceRepository
import com.football.domain.repository.TopicSync
import com.football.model.alerts.AlertEntity
import com.football.model.alerts.AlertKind
import com.football.model.alerts.AlertPreference
import com.football.model.alerts.AlertPresets
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AlertPreferenceUseCaseTest {

    private class InMemoryAlertPreferences : AlertPreferenceRepository {
        val rows = MutableStateFlow<Map<Pair<AlertEntity, String>, AlertPreference>>(emptyMap())
        val defaults = MutableStateFlow<Map<AlertEntity, String>>(emptyMap())
        override fun observe(entity: AlertEntity, entityId: String): Flow<AlertPreference?> = rows.map { it[entity to entityId] }
        override suspend fun getAll() = rows.value.values.toList()
        override suspend fun save(preference: AlertPreference) { rows.value += (preference.entity to preference.entityId) to preference }
        override suspend fun delete(entity: AlertEntity, entityId: String) { rows.value -= (entity to entityId) }
        override fun observeDefaultPreset(entity: AlertEntity) = defaults.map { it[entity] ?: AlertPresets.builtInDefault(entity) }
        override suspend fun setDefaultPreset(entity: AlertEntity, presetId: String) { defaults.value += entity to presetId }
    }

    private lateinit var repository: InMemoryAlertPreferences
    private var syncRequests = 0
    private lateinit var useCase: AlertPreferenceUseCase

    @Before
    fun setup() {
        repository = InMemoryAlertPreferences()
        syncRequests = 0
        useCase = AlertPreferenceUseCase(repository, object : TopicSync {
            override fun requestSync() { syncRequests++ }
        })
    }

    @Test
    fun `an untouched favourite shows its entity default`() = runTest {
        val team = useCase.observeSelection(AlertEntity.TEAM, "40").first()
        assertEquals(AlertPresets.GOALS_ONLY, team.presetId)
        assertEquals(setOf(AlertKind.GOAL, AlertKind.GOAL_DISALLOWED), team.kinds)

        assertEquals(setOf(AlertKind.GOAL, AlertKind.GOAL_DISALLOWED), useCase.observeSelection(AlertEntity.LEAGUE, "39").first().kinds)
        assertEquals(AlertPresets.OFF, useCase.observeSelection(AlertEntity.PLAYER, "1460").first().presetId)
    }

    @Test
    fun `picking a preset saves it and re-syncs topics`() = runTest {
        useCase.selectPreset(AlertEntity.TEAM, "40", AlertPresets.ALL)
        val team = useCase.observeSelection(AlertEntity.TEAM, "40").first()
        assertEquals(AlertPresets.ALL, team.presetId)
        assertEquals(AlertKind.entries.toSet(), team.kinds)
        assertEquals(1, syncRequests)
    }

    @Test
    fun `switching one kind makes a custom mix`() = runTest {
        val before = useCase.observeSelection(AlertEntity.TEAM, "40").first()
        useCase.toggleKind(before, AlertKind.RED_CARD)
        val after = useCase.observeSelection(AlertEntity.TEAM, "40").first()
        assertNull(after.presetId)
        assertTrue(AlertKind.RED_CARD in after.kinds)

        useCase.toggleKind(after, AlertKind.RED_CARD)
        assertEquals(AlertPresets.GOALS_ONLY, useCase.observeSelection(AlertEntity.TEAM, "40").first().presetId)
    }

    @Test
    fun `a changed default applies to favourites without their own choice`() = runTest {
        useCase.setDefaultPreset(AlertEntity.TEAM, AlertPresets.ALL)
        assertEquals(AlertPresets.ALL, useCase.observeSelection(AlertEntity.TEAM, "40").first().presetId)
        assertEquals(1, syncRequests)
    }

    @Test
    fun `a default saved from a removed preset reads as the built-in one`() = runTest {
        useCase.setDefaultPreset(AlertEntity.TEAM, "important")
        assertEquals(AlertPresets.GOALS_ONLY, useCase.observeDefaultPreset(AlertEntity.TEAM).first())
        assertEquals(AlertPresets.GOALS_ONLY, useCase.observeSelection(AlertEntity.TEAM, "40").first().presetId)
    }

    @Test
    fun `following a match uses the match default and ends after the alert window`() = runTest {
        val kickoff = 1_000_000L
        useCase.followMatch("1208021", kickoff)
        val saved = repository.rows.value[AlertEntity.MATCH to "1208021"]!!
        assertEquals(kickoff + AlertPreferenceUseCase.MATCH_ALERT_WINDOW_MS, saved.expiresAt)
        assertTrue(useCase.observeMatchFollowed("1208021") { kickoff }.first())
        assertFalse(useCase.observeMatchFollowed("1208021") { kickoff + AlertPreferenceUseCase.MATCH_ALERT_WINDOW_MS }.first())
    }

    @Test
    fun `a match is off until followed, and again once its alerts end`() = runTest {
        assertEquals(AlertPresets.OFF, useCase.observeSelection(AlertEntity.MATCH, "1208021").first().presetId)
        useCase.followMatch("1208021", kickoffMillis = 0L)
        assertEquals(AlertPresets.GOALS_ONLY, useCase.observeSelection(AlertEntity.MATCH, "1208021") { 0L }.first().presetId)
        assertEquals(
            AlertPresets.OFF,
            useCase.observeSelection(AlertEntity.MATCH, "1208021") { AlertPreferenceUseCase.MATCH_ALERT_WINDOW_MS }.first().presetId,
        )
    }

    @Test
    fun `switching a match back on after turning it off still expires`() = runTest {
        useCase.selectPreset(AlertEntity.MATCH, "1208021", AlertPresets.GOALS_ONLY)
        assertTrue(repository.rows.value[AlertEntity.MATCH to "1208021"]!!.expiresAt != null)
    }

    @Test
    fun `turning a followed match off unfollows it`() = runTest {
        useCase.followMatch("1208021", 0L)
        useCase.selectPreset(AlertEntity.MATCH, "1208021", AlertPresets.OFF)
        assertNull(repository.rows.value[AlertEntity.MATCH to "1208021"])
    }

    @Test
    fun `turning a favourite off is kept, so its default doesn't come back`() = runTest {
        useCase.selectPreset(AlertEntity.TEAM, "40", AlertPresets.OFF)
        assertEquals(AlertPresets.OFF, useCase.observeSelection(AlertEntity.TEAM, "40").first().presetId)
    }
}

class AlertTopicPlannerTest {

    private val favourites = mapOf(
        AlertEntity.TEAM to setOf("40"),
        AlertEntity.LEAGUE to setOf("39"),
        AlertEntity.PLAYER to setOf("1460"),
    )

    @Test
    fun `untouched favourites get their default topics`() {
        val topics = AlertTopicPlanner.desiredTopics(favourites, emptyList(), emptyMap(), now = 0L)
        assertTrue("team_40_goal" in topics && "team_40_var" in topics)
        assertFalse("team_40_kickoff" in topics)
        assertTrue("league_39_goal" in topics)
        assertFalse("league_39_ft" in topics)
        assertFalse(topics.any { it.startsWith("player_") })
    }

    @Test
    fun `own choices, default changes and followed matches are applied`() {
        val preferences = listOf(
            AlertPreference(AlertEntity.TEAM, "40", setOf(AlertKind.GOAL)),
            AlertPreference(AlertEntity.MATCH, "1208021", setOf(AlertKind.FULL_TIME), expiresAt = 100L),
            AlertPreference(AlertEntity.MATCH, "999", setOf(AlertKind.GOAL), expiresAt = 10L),
        )
        val topics = AlertTopicPlanner.desiredTopics(
            favourites, preferences, mapOf(AlertEntity.LEAGUE to AlertPresets.OFF), now = 50L,
        )
        assertEquals(
            setOf("team_40_goal", "match_1208021_ft"),
            topics,
        )
    }

    @Test
    fun `legacy topics and stale choices are found`() {
        assertEquals(setOf("team_40", "league_39", "player_1460"), AlertTopicPlanner.legacyTopics(favourites))
        val stale = AlertTopicPlanner.stalePreferences(
            favourites,
            listOf(
                AlertPreference(AlertEntity.TEAM, "40", setOf(AlertKind.GOAL)),
                AlertPreference(AlertEntity.TEAM, "33", setOf(AlertKind.GOAL)),
                AlertPreference(AlertEntity.MATCH, "1", setOf(AlertKind.GOAL), expiresAt = 10L),
            ),
            now = 50L,
        )
        assertEquals(listOf("33", "1"), stale.map { it.entityId })
    }
}
