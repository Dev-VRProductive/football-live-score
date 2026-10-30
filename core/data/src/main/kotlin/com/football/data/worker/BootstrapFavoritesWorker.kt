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
import com.football.common.result.Result as DataResult
import com.football.data.di.MyEntryPoint
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first
import timber.log.Timber
import java.util.concurrent.TimeUnit

/**
 * Follows the bootstrap API's default teams and leagues for the user's country, once per install,
 * so users who installed before onboarding offered them get the same start as new users. New
 * users get them during onboarding, which sets the same flag, so this then does nothing.
 */
@HiltWorker
class BootstrapFavoritesWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {
    // Like the other workers: dependencies come from the entry point
    private val entryPoint by lazy { EntryPointAccessors.fromApplication(appContext, MyEntryPoint::class.java) }

    override suspend fun doWork(): Result {
        val favorites = entryPoint.favoriteUseCase()
        if (favorites.isBootstrapApplied()) return Result.success()
        // Onboarding shows the defaults itself; it runs this same step once the user sees it
        if (!entryPoint.provideDataStore().isBoardingCompleted().first()) return Result.success()

        return when (val result = favorites.applyBootstrapDefaults()) {
            is DataResult.Success -> {
                Timber.d("BootstrapFavorites: followed defaults for ${result.data.countryName}")
                // New favourites need their alert topics
                entryPoint.topicSync().requestSync()
                Result.success()
            }
            // The flag stays unset, so a later launch tries again if these retries run out
            else -> if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val UNIQUE_NAME = "BootstrapFavorites"
        private const val MAX_ATTEMPTS = 3

        fun request(): OneTimeWorkRequest =
            OneTimeWorkRequestBuilder<BootstrapFavoritesWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .addTag(UNIQUE_NAME)
                .build()
    }
}
