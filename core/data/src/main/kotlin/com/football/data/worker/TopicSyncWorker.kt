package com.football.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkerParameters
import com.football.data.di.MyEntryPoint
import com.football.datastore.keys.PreferencesKeys
import com.football.domain.domain.AlertTopicPlanner
import com.football.domain.repository.AlertPreferenceRepository
import com.football.domain.repository.DataStoreRepository
import com.football.domain.repository.FavoriteRepository
import com.football.model.alerts.AlertEntity
import com.google.firebase.messaging.FirebaseMessaging
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.concurrent.TimeUnit

/**
 * Subscribes and unsubscribes FCM topics until the device is on exactly the topics its favourites
 * and alert choices call for (see [AlertTopicPlanner]). Only the difference from the last run is
 * sent to FCM. The first run on 3.1+ also leaves the whole-item topics older versions used.
 */
@HiltWorker
class TopicSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {
    // Like SyncDataWorker: this module doesn't generate Hilt worker factories, so WorkManager
    // builds the worker by reflection and dependencies come from the entry point
    private val entryPoint by lazy { EntryPointAccessors.fromApplication(appContext, MyEntryPoint::class.java) }
    private val favoriteRepository: FavoriteRepository get() = entryPoint.favoriteRepository()
    private val alertPreferences: AlertPreferenceRepository get() = entryPoint.alertPreferenceRepository()
    private val dataStore: DataStoreRepository get() = entryPoint.provideDataStore()

    override suspend fun doWork(): Result = runLock.withLock {
        val messaging = FirebaseMessaging.getInstance()
        val now = System.currentTimeMillis()
        val favourites = mapOf(
            AlertEntity.TEAM to favoriteRepository.getAllTeams().first().mapNotNullTo(mutableSetOf()) { it.id?.toString() },
            AlertEntity.LEAGUE to favoriteRepository.getAllLeagues().first().mapNotNullTo(mutableSetOf()) { it.id?.toString() },
            AlertEntity.PLAYER to favoriteRepository.getAllPlayers().first().mapNotNullTo(mutableSetOf()) { it.id?.toString() },
        )

        val preferences = alertPreferences.getAll()
        val stale = AlertTopicPlanner.stalePreferences(favourites, preferences, now)
        stale.forEach { alertPreferences.delete(it.entity, it.entityId) }
        val defaults = AlertEntity.entries.associateWith { alertPreferences.observeDefaultPreset(it).first() }
        val desired = AlertTopicPlanner.desiredTopics(favourites, preferences - stale.toSet(), defaults, now)

        val subscribed = dataStore.getString(PreferencesKeys.ALERT_SUBSCRIBED_TOPICS).first()
            .split(',').filter { it.isNotBlank() }.toMutableSet()
        var failures = 0
        try {
            for (topic in desired - subscribed) {
                runCatching { messaging.subscribeToTopic(topic).await() }
                    .onSuccess { subscribed += topic }
                    .onFailure { failures++; Timber.w(it, "TopicSync: subscribe $topic failed") }
            }
            for (topic in subscribed - desired) {
                runCatching { messaging.unsubscribeFromTopic(topic).await() }
                    .onSuccess { subscribed -= topic }
                    .onFailure { failures++; Timber.w(it, "TopicSync: unsubscribe $topic failed") }
            }
            if (dataStore.getString(PreferencesKeys.ALERT_LEGACY_TOPICS_LEFT).first() != "true") {
                val legacyFailures = AlertTopicPlanner.legacyTopics(favourites).count { topic ->
                    runCatching { messaging.unsubscribeFromTopic(topic).await() }.isFailure
                }
                if (legacyFailures == 0) dataStore.setValue(PreferencesKeys.ALERT_LEGACY_TOPICS_LEFT, "true")
                failures += legacyFailures
            }
        } finally {
            // Record progress even when cancelled by a newer request, so the next run diffs correctly
            withContext(NonCancellable) {
                dataStore.setValue(PreferencesKeys.ALERT_SUBSCRIBED_TOPICS, subscribed.joinToString(","))
            }
        }
        Timber.d("TopicSync: ${desired.size} topics wanted, ${subscribed.size} subscribed, $failures failed")
        if (failures == 0) Result.success() else Result.retry()
    }

    companion object {
        const val UNIQUE_NAME = "TopicSync"

        // Runs started by different requests (a change, app start) must not interleave
        private val runLock = Mutex()

        fun request(initialDelaySeconds: Long = 0): OneTimeWorkRequest =
            OneTimeWorkRequestBuilder<TopicSyncWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .setInitialDelay(initialDelaySeconds, TimeUnit.SECONDS)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .addTag(UNIQUE_NAME)
                .build()
    }
}
