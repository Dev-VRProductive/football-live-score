package com.football.network.websocket

import com.football.model.LiveMatchUpdate
import kotlinx.coroutines.flow.Flow

interface LiveMatchWebSocketDataSource {
    fun observeLiveMatch(fixtureId: Long): Flow<LiveMatchUpdate>
}
