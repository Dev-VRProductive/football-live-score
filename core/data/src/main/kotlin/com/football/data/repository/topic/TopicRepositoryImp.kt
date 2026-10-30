package com.football.data.repository.topic

import com.football.data.messaging.FootballTopic
import com.football.domain.repository.TopicRepository
import com.football.domain.repository.TopicSync
import javax.inject.Inject

/**
 * Favourite changes no longer subscribe whole-item topics (`team_40`). They queue a [TopicSync],
 * which works out the per-kind topics (`team_40_goal`...) from the fan's alert choices.
 */
class TopicRepositoryImp @Inject constructor(private val topicSync: TopicSync) : TopicRepository {
    override fun subscribeToPlayer(playerId: String) = topicSync.requestSync()

    override fun unsubscribeFromPlayer(playerId: String) = topicSync.requestSync()

    override fun subscribeToTeam(teamId: String) = topicSync.requestSync()

    override fun unsubscribeFromTeam(teamId: String) = topicSync.requestSync()

    override fun subscribeToLeague(leagueId: String) = topicSync.requestSync()

    override fun unsubscribeFromLeague(leagueId: String) = topicSync.requestSync()

    override fun subscribeGeneralTopic() {
        FootballTopic.subscribeGeneralTopic()
    }
}
