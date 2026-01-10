package com.football.data.repository.topic

import com.football.data.messaging.FootballTopic
import com.football.domain.repository.TopicRepository
import javax.inject.Inject

class TopicRepositoryImp @Inject constructor() : TopicRepository {
    override fun subscribeToPlayer(playerId: String) {
        FootballTopic.subscribePlayer(playerId)
    }

    override fun unsubscribeFromPlayer(playerId: String) {
        FootballTopic.unSubscribePlayer(playerId)
    }

    override fun subscribeToTeam(teamId: String) {
        FootballTopic.subscribeTeam(teamId)
    }

    override fun unsubscribeFromTeam(teamId: String) {
        FootballTopic.unSubscribeTeam(teamId)
    }

    override fun subscribeToLeague(leagueId: String) {
        FootballTopic.subscribeLeague(leagueId)
    }

    override fun unsubscribeFromLeague(leagueId: String) {
        FootballTopic.unSubscribeLeague(leagueId)
    }

    override fun subscribeGeneralTopic() {
        FootballTopic.subscribeGeneralTopic()
    }
}
