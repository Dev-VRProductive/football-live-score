package com.football.score.app.di

import com.football.common.ReviewPrompter
import com.football.score.app.review.ReviewPromptManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ReviewModule {

    @Binds
    abstract fun bindReviewPrompter(
        reviewPromptManager: ReviewPromptManager
    ): ReviewPrompter
}
