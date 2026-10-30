package com.football.data.di

import com.football.data.repository.datastore.DataStoreRepositoryImp
import com.football.data.repository.firestore.FireStoreRepositoryImp
import com.football.data.repository.following.FavoriteRepositoryImp
import com.football.data.repository.league.LeagueRepositoryImp
import com.football.data.repository.match.MatchRepositoryImp
import com.football.data.repository.player.PlayerRepositoryImp
import com.football.data.repository.poll.PollRepositoryImp
import com.football.data.repository.standing.StandingsRepositoryImp
import com.football.data.repository.team.TeamRepositoryImp
import com.football.data.repository.venue.VenueRepositoryImp
import com.football.data.util.ConnectivityManagerNetworkMonitor
import com.football.data.util.NetworkMonitor
import com.football.data.util.TimeZoneBroadcastMonitor
import com.football.data.util.TimeZoneMonitor
import com.football.domain.repository.DataStoreRepository
import com.football.domain.repository.FavoriteRepository
import com.football.domain.repository.FireStoreRepository
import com.football.domain.repository.LeagueRepository
import com.football.domain.repository.MatchRepository
import com.football.domain.repository.PlayerRepository
import com.football.domain.repository.PollRepository
import com.football.domain.repository.StandingRepository
import com.football.domain.repository.TeamRepository
import com.football.domain.repository.VenueRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    abstract fun bindMatchRepository(
        matchRepositoryImp: MatchRepositoryImp
    ): MatchRepository

    @Binds
    internal abstract fun bineLeagueRepository(
        leagueRepositoryImp: LeagueRepositoryImp
    ): LeagueRepository

    @Binds
    internal abstract fun bindTeamRepository(
        teamRepositoryImp: TeamRepositoryImp
    ): TeamRepository

    @Binds
    abstract fun bindFavoriteRepository(
        followingRepositoryImp: FavoriteRepositoryImp
    ): FavoriteRepository

    @Binds
    internal abstract fun bindStandingRepository(
        standingRepository: StandingsRepositoryImp
    ): StandingRepository

    @Binds
    internal abstract fun bindVenueRepository(
        venueRepository: VenueRepositoryImp
    ): VenueRepository

    @Binds
    internal abstract fun bindPlayerRepository(
        playerRepository: PlayerRepositoryImp
    ): PlayerRepository


    @Binds
    internal abstract fun bindsNetworkMonitor(
        networkMonitor: ConnectivityManagerNetworkMonitor,
    ): NetworkMonitor

    @Binds
    abstract fun bindDataStoreRepository(
        dataStoreRepositoryImp: DataStoreRepositoryImp
    ): DataStoreRepository

    @Binds
    internal abstract fun binds(impl: TimeZoneBroadcastMonitor): TimeZoneMonitor

    @Binds
    abstract fun firestoreRepository(
        fireStoreRepositoryImp: FireStoreRepositoryImp
    ): FireStoreRepository

    @Binds
    abstract fun bindNewsRepository(
        newsRepositoryImp: com.football.data.repository.news.NewsRepositoryImp
    ): com.football.domain.repository.NewsRepository

    @Binds
    abstract fun bindAlertPreferenceRepository(
        impl: com.football.data.repository.alerts.AlertPreferenceRepositoryImp
    ): com.football.domain.repository.AlertPreferenceRepository

    @Binds
    abstract fun bindTopicSync(
        impl: com.football.data.repository.alerts.TopicSyncImp
    ): com.football.domain.repository.TopicSync

    @Binds
    abstract fun bindTopicRepository(
        topicRepositoryImp: com.football.data.repository.topic.TopicRepositoryImp
    ): com.football.domain.repository.TopicRepository

    @Binds
    abstract fun bindVideoRepository(
        videoRepositoryImp: com.football.data.repository.video.VideoRepositoryImpl
    ): com.football.data.repository.video.VideoRepository

    @Binds
    abstract fun bindPollRepository(
        pollRepositoryImp: PollRepositoryImp
    ): PollRepository

    @Binds
    abstract fun bindDeviceLocaleProvider(
        provider: com.football.data.util.AndroidDeviceLocaleProvider
    ): com.football.domain.repository.DeviceLocaleProvider
}

@Module
@InstallIn(SingletonComponent::class)
object JsonModule {
    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }
}