package com.football.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.football.common.extensions.getAndroidId
import com.football.common.extensions.recordException
import com.football.common.extensions.toStringOrEmpty
import com.football.data.di.MyEntryPoint
import com.football.data.firestore.FireStoreCollection.FAVORITES
import com.football.data.firestore.FireStoreCollection.ITEMS
import com.football.data.firestore.FireStoreDocument.USERS
import com.football.data.firestore.FireStoreFields
import com.football.data.messaging.FootballTopic
import com.football.score.database.model.League
import com.football.score.database.model.Player
import com.football.score.database.model.Team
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
                    val team = it.toObject(Team::class.java)
                    if (team != null) {
                        CoroutineScope(Dispatchers.IO).launch {
                            FootballTopic.subscribeTeam(team.id.toStringOrEmpty())
                            try {
                                myEntryPoint.favoriteRepository().addTeamToFavorite(team)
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
                    val player = it.toObject(Player::class.java)
                    if (player != null) {
                        CoroutineScope(Dispatchers.IO).launch {
                            FootballTopic.subscribePlayer(player.id.toStringOrEmpty())
                            try {
                                myEntryPoint.favoriteRepository().addPlayerToFavorite(player)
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
                    val league = it.toObject(League::class.java)
                    league?.synced = true
                    if (league != null) {
                        CoroutineScope(Dispatchers.IO).launch {
                            FootballTopic.subscribeLeague(league.id.toStringOrEmpty())
                            try {
                                myEntryPoint.favoriteRepository().addLeagueToFavorite(league)
                            } catch (e: Exception) {
                                e.recordException()
                            }
                        }
                    }
                }
            }.addOnFailureListener { e -> onFailure(e) }
    }
}