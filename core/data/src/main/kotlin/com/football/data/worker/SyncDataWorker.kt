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
import com.football.datastore.keys.PreferencesKeys.SYNC_WITH_FIRESTORE
import com.football.model.League
import com.football.model.Player
import com.football.model.Team
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.remoteconfig.remoteConfig
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import timber.log.Timber
import com.football.score.database.model.League as DbLeague
import com.football.score.database.model.Player as DbPlayer
import com.football.score.database.model.Team as DbTeam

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
            val dataStore = myEntryPoint.provideDataStore()
            val isSyncDone = dataStore.isDataSync().first()
            if (!isSyncDone) {
                // RemoteConfigInitializer schedules its own fetch as a separate, independently
                // timed periodic worker (network-constrained, 24h interval) — there's no ordering
                // guarantee it has already run and written SYNC_WITH_FIRESTORE into DataStore by
                // the time this worker (a plain OneTimeWorkRequest with no constraints) executes,
                // especially on a fresh install. Fetching it directly here, rather than trusting
                // whatever's already in DataStore, closes that race instead of depending on timing
                // that happened to favor one build over another.
                val isFireStoreSyncEnabled = fetchSyncWithFirestoreFlag(dataStore)
                if (isFireStoreSyncEnabled) {
                    val teamJob = async {
                        addingFavoritesTeams { e ->
                            Timber.d("$TAG addingFavoritesTeams: ${e.localizedMessage}")
                        }
                    }
                    val leagueJob = async {
                        addingFavoritesLeagues { e ->
                            Timber.d("$TAG addingFavoritesLeagues: ${e.localizedMessage}")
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
                    val alertJob = async {
                        // Per-item alert choices; topics follow from them in TopicSyncWorker, which
                        // runs after this worker (see SyncInitializer)
                        runCatching { myEntryPoint.alertPreferenceRepository().restoreFromFirestore() }
                            .onFailure { e -> Timber.d("$TAG restoreAlertPreferences: ${e.localizedMessage}") }
                    }
                    // Wait for all jobs to finish
                    teamJob.await()
                    leagueJob.await()
                    playerJob.await()
                    generalJob.await()
                    alertJob.await()
                    dataStore.onSyncCompleted()
                }
            }
            Result.success()
        } catch (e: Exception) {
            Timber.e(e)
            Result.failure()
        }
    }

    /**
     * Fetches Remote Config directly (rather than trusting whatever RemoteConfigWorker's own,
     * separately-scheduled periodic run may or may not have already saved) and persists the
     * resolved value to DataStore so other readers (e.g. FireStoreRepositoryImp's write path)
     * see the same up-to-date flag for the rest of this app session. Falls back to whatever's
     * already cached in DataStore if the fetch itself fails (offline, throttled, etc.) instead
     * of blocking restore entirely on a network call.
     */
    private suspend fun fetchSyncWithFirestoreFlag(
        dataStore: com.football.domain.repository.DataStoreRepository
    ): Boolean {
        return try {
            Firebase.remoteConfig.fetchAndActivate().await()
            val isEnabled = Firebase.remoteConfig.getBoolean(SYNC_WITH_FIRESTORE)
            dataStore.setValue(SYNC_WITH_FIRESTORE, isEnabled)
            isEnabled
        } catch (e: Exception) {
            Timber.e(e, "$TAG fetchSyncWithFirestoreFlag: falling back to cached DataStore value")
            dataStore.isDataSyncWithFireStore().first()
        }
    }

    suspend fun addingFavoritesTeams(
        onFailure: (Exception) -> Unit
    ) {
        Timber.d("addingFavoritesTeams: ")
        try {
            val result = db.collection(USERS).document(getAndroidId(appContext).toStringOrEmpty())
                .collection(FAVORITES).document(FireStoreFields.TEAMS)
                .collection(ITEMS) // Get all favorite items inside the type
                .get().await()
            Timber.d("addingFavoritesTeams: ${result.size()}")
            result.documents.forEach {
                // A per-document try/catch, not just the outer one — toObject() failing on one
                // malformed favorite (e.g. a stale schema from an older app version) used to abort
                // the whole forEach via the outer catch, silently skipping every favorite after it.
                val dbTeam = try {
                    it.toObject(DbTeam::class.java)
                } catch (e: Exception) {
                    e.recordException()
                    null
                }
                if (dbTeam != null) {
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
        } catch (e: Exception) {
            onFailure(e)
        }
    }

    suspend fun addingFavoritesPlayers(
        onFailure: (Exception) -> Unit
    ) {
        Timber.d("addingFavoritesPlayers: ")
        try {
            val result = db.collection(USERS).document(getAndroidId(appContext).toStringOrEmpty())
                .collection(FAVORITES).document(FireStoreFields.PLAYERS)
                .collection(ITEMS) // Get all favorite items inside the type
                .get().await()
            Timber.d("addingFavoritesPlayers: ${result.size()}")

            result.documents.forEach {
                val dbPlayer = try {
                    it.toObject(DbPlayer::class.java)
                } catch (e: Exception) {
                    e.recordException()
                    null
                }
                if (dbPlayer != null) {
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
        } catch (e: Exception) {
            onFailure(e)
        }
    }

    fun addGeneralTopic() {
        FootballTopic.subscribeGeneralTopic()
    }

    suspend fun addingFavoritesLeagues(
        onFailure: (Exception) -> Unit
    ) {
        Timber.d("addingFavoritesLeagues: ")
        try {
            val result = db.collection(USERS).document(getAndroidId(appContext).toStringOrEmpty())
                .collection(FAVORITES).document(FireStoreFields.LEAGUES)
                .collection(ITEMS) // Get all favorite items inside the type
                .get().await()
            Timber.d("addingFavoritesLeagues: ${result.size()}")

            result.documents.forEach {
                val dbLeague = try {
                    it.toObject(DbLeague::class.java)
                } catch (e: Exception) {
                    e.recordException()
                    null
                }
                if (dbLeague != null) {
                    // dbLeague.synced = true // No need to set on DB entity, we pass true to repo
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
        } catch (e: Exception) {
            onFailure(e)
        }
    }
}