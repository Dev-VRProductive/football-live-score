package com.football.data.di

import com.football.data.repository.datastore.DataStoreRepository
import com.football.data.repository.datastore.DataStoreRepositoryImp
import com.football.data.repository.firestore.FireStoreRepository
import com.football.data.repository.firestore.FireStoreRepositoryImp
import com.football.data.repository.following.FavoriteRepository
import com.football.data.repository.following.FavoriteRepositoryImp
import com.football.data.repository.league.LeagueRepository
import com.football.data.repository.league.LeagueRepositoryImp
import com.football.data.repository.match.MatchRepository
import com.football.data.repository.match.MatchRepositoryImp
import com.football.data.repository.player.PlayerRepository
import com.football.data.repository.player.PlayerRepositoryImp
import com.football.data.repository.standing.StandingRepository
import com.football.data.repository.standing.StandingsRepositoryImp
import com.football.data.repository.team.TeamRepository
import com.football.data.repository.team.TeamRepositoryImp
import com.football.data.repository.venue.VenueRepository
import com.football.data.repository.venue.VenueRepositoryImp
import com.football.data.util.ConnectivityManagerNetworkMonitor
import com.football.data.util.NetworkMonitor
import com.football.data.util.TimeZoneBroadcastMonitor
import com.football.data.util.TimeZoneMonitor
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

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
    ): com.football.data.repository.news.NewsRepository
}
