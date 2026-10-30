package com.football.domain.domain

import com.football.common.result.Result
import com.football.domain.fake.FakeDataStoreRepository
import com.football.domain.fake.FakeFavoriteRepository
import com.football.domain.repository.FireStoreRepository
import com.football.domain.repository.TopicRepository
import com.football.model.League
import com.football.model.Player
import com.football.model.Team
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FavoriteBootstrapTest {

    // The fake bootstrap response has no defaults, so nothing is followed and these stay unused
    private val fireStore = object : FireStoreRepository {
        override suspend fun addFCMToken(fcmToken: String) = error("unused")
        override suspend fun addFavTeam(team: Team, onSuccess: (Boolean) -> Unit) = error("unused")
        override suspend fun addFavPlayer(player: Player, onSuccess: (Boolean) -> Unit) = error("unused")
        override suspend fun addFavLeague(league: League, onSuccess: (Boolean) -> Unit) = error("unused")
        override suspend fun removeFavorite(leagueId: String, type: String, onSuccess: (Boolean) -> Unit) = error("unused")
    }
    private val topics = object : TopicRepository {
        override fun subscribeToPlayer(playerId: String) = error("unused")
        override fun unsubscribeFromPlayer(playerId: String) = error("unused")
        override fun subscribeToTeam(teamId: String) = error("unused")
        override fun unsubscribeFromTeam(teamId: String) = error("unused")
        override fun subscribeToLeague(leagueId: String) = error("unused")
        override fun unsubscribeFromLeague(leagueId: String) = error("unused")
        override fun subscribeGeneralTopic() = error("unused")
    }

    @Test
    fun `applying the bootstrap defaults marks them applied, so the launch worker skips them`() = runTest {
        val useCase = FavoriteUseCase(FakeFavoriteRepository(), FakeDataStoreRepository(), fireStore, topics, StandardTestDispatcher(testScheduler))
        assertFalse(useCase.isBootstrapApplied())

        assertTrue(useCase.applyBootstrapDefaults() is Result.Success)

        assertTrue(useCase.isBootstrapApplied())
    }
}
