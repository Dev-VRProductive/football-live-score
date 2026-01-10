package com.football.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.football.common.FireStoreCollection.FAVORITES
import com.football.common.FireStoreCollection.ITEMS
import com.football.common.FireStoreDocument.USERS
import com.football.common.FireStoreFields
import com.football.common.extensions.getAndroidId
import com.football.common.extensions.recordException
import com.football.common.extensions.toStringOrEmpty
import com.football.data.di.MyEntryPoint
import com.football.data.messaging.FootballTopic
import com.football.domain.repository.DataStoreRepository
import com.football.score.database.model.League as DbLeague
import com.football.score.database.model.Player as DbPlayer
import com.football.score.database.model.Team as DbTeam
import com.football.model.League
import com.football.model.Player
import com.football.model.Team
import com.google.firebase.firestore.FirebaseFirestore
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

@HiltWorker
class SyncDataWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted private val workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {
    private val TAG: String = "SyncDataWorker"
    private val myEntryPoint by lazy {
        EntryPointAccessors.fromApplication(
            appContext, MyEntryPoint::class.java
        )
    }

    ///SYNC_WITH_FIRESTORE
    private val db = FirebaseFirestore.getInstance()

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            Timber.d("$TAG doWork: ${getAndroidId(appContext).toStringOrEmpty()}")
            myEntryPoint.provideDataStore().isDataSync().collectLatest { isSyncDone ->
                if (!isSyncDone) {
                    myEntryPoint.provideDataStore().isDataSyncWithFireStore().collectLatest {
                        if (it) {
                            val teamJob = async {
                                addingFavoritesTeams { e ->
                                    Timber.d(
                                        "$TAG addingFavoritesTeams: ${e.localizedMessage}"
                                    )
                                }
                            }
                            val leagueJob = async {
                                addingFavoritesLeagues { e ->
                                    Timber.d(
                                        "$TAG addingFavoritesLeagues: ${e.localizedMessage}"
                                    )
                                }
                            }
                            val playerJob = async {
                                addingFavoritesPlayers { e ->
                                    Timber.d("addingFavoritesPlayers: ${e.localizedMessage}")
                                }
                            }
                            val generalJob = async {
                                addGeneralTopic()
                            }
                            // Wait for all jobs to finish
                            teamJob.await()
                            leagueJob.await()
                            playerJob.await()
                            generalJob.await()
                            myEntryPoint.provideDataStore().onSyncCompleted()
                        }
                    }
                }
            }
            Result.success()
        } catch (e: Exception) {
            Timber.e(e)
            Result.failure()
        }
    }

    fun addingFavoritesTeams(
        onFailure: (Exception) -> Unit
    ) {
        Timber.d("addingFavoritesTeams: ")
        db.collection(USERS).document(getAndroidId(appContext).toStringOrEmpty())
            .collection(FAVORITES).document(FireStoreFields.TEAMS)
            .collection(ITEMS) // Get all favorite items inside the type
            .get().addOnSuccessListener { result ->
                Timber.d("addingFavoritesTeams: ${result.size()}")
                result.documents.forEach {
                    val dbTeam = it.toObject(DbTeam::class.java)
                    if (dbTeam != null) {
                        CoroutineScope(Dispatchers.IO).launch {
                            FootballTopic.subscribeTeam(dbTeam.id.toStringOrEmpty())
                            try {
                                val domainTeam = Team(
                                    id = dbTeam.id,
                                    code = dbTeam.code,
                                    country = dbTeam.country,
                                    founded = dbTeam.founded,
                                    logo = dbTeam.logo,
                                    name = dbTeam.name,
                                    national = dbTeam.national
                                )
                                myEntryPoint.favoriteRepository().addTeamToFavorite(domainTeam, true)
                            } catch (e: Exception) {
                                e.recordException()
                            }
                        }
                    }
                }
            }.addOnFailureListener { e -> onFailure(e) }
    }

    fun addingFavoritesPlayers(
        onFailure: (Exception) -> Unit
    ) {
        Timber.d("addingFavoritesPlayers: ")

        db.collection(USERS).document(getAndroidId(appContext).toStringOrEmpty())
            .collection(FAVORITES).document(FireStoreFields.PLAYERS)
            .collection(ITEMS) // Get all favorite items inside the type
            .get().addOnSuccessListener { result ->
                Timber.d("addingFavoritesPlayers: ${result.size()}")

                result.documents.forEach {
                    val dbPlayer = it.toObject(DbPlayer::class.java)
                    if (dbPlayer != null) {
                        CoroutineScope(Dispatchers.IO).launch {
                            FootballTopic.subscribePlayer(dbPlayer.id.toStringOrEmpty())
                            try {
                                val domainPlayer = Player(
                                    id = dbPlayer.id,
                                    age = dbPlayer.age,
                                    name = dbPlayer.name,
                                    number = dbPlayer.number,
                                    photo = dbPlayer.photo,
                                    position = dbPlayer.position
                                )
                                myEntryPoint.favoriteRepository().addPlayerToFavorite(domainPlayer, true)
                            } catch (e: Exception) {
                                e.recordException()
                            }
                        }
                    }
                }
            }.addOnFailureListener { e -> onFailure(e) }
    }

    fun addGeneralTopic() {
        FootballTopic.subscribeGeneralTopic()
    }

    fun addingFavoritesLeagues(
        onFailure: (Exception) -> Unit
    ) {
        Timber.d("addingFavoritesLeagues: ")
        db.collection(USERS).document(getAndroidId(appContext).toStringOrEmpty())
            .collection(FAVORITES).document(FireStoreFields.LEAGUES)
            .collection(ITEMS) // Get all favorite items inside the type
            .get().addOnSuccessListener { result ->
                Timber.d("addingFavoritesLeagues: ${result.size()}")

                result.documents.forEach {
                    val dbLeague = it.toObject(DbLeague::class.java)
                    if (dbLeague != null) {
                        // dbLeague.synced = true // No need to set on DB entity, we pass true to repo
                        CoroutineScope(Dispatchers.IO).launch {
                            FootballTopic.subscribeLeague(dbLeague.id.toStringOrEmpty())
                            try {
                                val domainLeague = League(
                                    id = dbLeague.id,
                                    logo = dbLeague.logo,
                                    name = dbLeague.name,
                                    type = dbLeague.type
                                    // other fields default
                                )
                                myEntryPoint.favoriteRepository().addLeagueToFavorite(domainLeague, true)
                            } catch (e: Exception) {
                                e.recordException()
                            }
                        }
                    }
                }
            }.addOnFailureListener { e -> onFailure(e) }
    }
}