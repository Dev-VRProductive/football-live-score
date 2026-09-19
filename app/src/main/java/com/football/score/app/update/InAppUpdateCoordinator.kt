package com.football.score.app.update

import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.football.model.InAppUpdateConfig
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import timber.log.Timber

/**
 * Owns the Play In-App Update flow: deciding whether the current version needs a forced/flexible
 * update, launching it, and reporting completion.
 *
 * Must be constructed as a property (not lazily inside onCreate) — [ComponentActivity.registerForActivityResult]
 * requires the launcher to be registered before the owning Activity reaches STARTED, and property
 * initializers run during construction, before onCreate's body.
 */
class InAppUpdateCoordinator(
    private val activity: ComponentActivity,
    private val onUpdateDownloaded: () -> Unit
) {
    private val appUpdateManager by lazy { AppUpdateManagerFactory.create(activity) }

    private val intentSenderLauncher = activity.registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        Timber.d("InAppUpdate: result ${result.resultCode}")
    }

    /**
     * Given the remote-config-driven update policy and the app's current version code, starts
     * the appropriate (immediate/flexible) update flow if one is actually required.
     */
    fun maybeStartUpdate(config: InAppUpdateConfig, currentVersionCode: Long) {
        if (!config.inAppUpdateEnable) return
        val needsUpdate =
            (config.updateType == "IMMEDIATE" && currentVersionCode < config.targetForcedVersion) ||
                    (config.updateType == "FLEXIBLE" && currentVersionCode < config.targetFlexibleVersion)
        if (!needsUpdate) return

        try {
            val appUpdateInfoTask = appUpdateManager.appUpdateInfo
            appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
                if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
                    val installType =
                        if (config.updateType == "IMMEDIATE") AppUpdateType.IMMEDIATE else AppUpdateType.FLEXIBLE
                    val listener = InstallStateUpdatedListener { state ->
                        if (state.installStatus() == InstallStatus.DOWNLOADED) {
                            onUpdateDownloaded()
                        }
                    }
                    appUpdateManager.registerListener(listener)
                    appUpdateManager.startUpdateFlowForResult(
                        appUpdateInfo,
                        intentSenderLauncher,
                        AppUpdateOptions.newBuilder(installType).build()
                    )
                }
            }
            appUpdateInfoTask.addOnFailureListener {
                Timber.d("InAppUpdate: Failure: ${it.localizedMessage}")
            }
        } catch (e: Exception) {
            Timber.e(e, "InAppUpdate: startUpdateFlow failed")
        }
    }

    /** Called when the user taps "Restart" on the update-downloaded snackbar. */
    fun completeUpdate() {
        appUpdateManager.completeUpdate()
    }
}
