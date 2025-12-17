package com.football.score.app.review

import com.football.common.ReviewPrompter
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReviewPromptManager @Inject constructor() : ReviewPrompter {

    private val _reviewEvents = Channel<Unit>(Channel.BUFFERED)
    val reviewEvents = _reviewEvents.receiveAsFlow()

    override fun tryPromptReview() {
        _reviewEvents.trySend(Unit)
    }
}
