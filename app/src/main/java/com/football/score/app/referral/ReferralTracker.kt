package com.football.score.app.referral

import android.content.Context
import com.android.installreferrer.api.InstallReferrerClient
import com.android.installreferrer.api.InstallReferrerStateListener
import com.football.common.extensions.recordException
import timber.log.Timber

/**
 * Reads the Play install-referrer once per app install and reports it via [onReferrerReceived].
 */
class ReferralTracker(
    private val context: Context,
    private val onReferrerReceived: (String) -> Unit
) {
    fun track() {
        try {
            val referrerClient = InstallReferrerClient.newBuilder(context).build()
            referrerClient.startConnection(object : InstallReferrerStateListener {
                override fun onInstallReferrerSetupFinished(responseCode: Int) {
                    when (responseCode) {
                        InstallReferrerClient.InstallReferrerResponse.OK -> {
                            try {
                                onReferrerReceived(referrerClient.installReferrer.installReferrer)
                            } catch (e: Exception) {
                                e.recordException()
                            } finally {
                                referrerClient.endConnection()
                            }
                        }

                        else -> {
                            Timber.tag("Referrer").e("Failed with response code: $responseCode")
                            referrerClient.endConnection()
                        }
                    }
                }

                override fun onInstallReferrerServiceDisconnected() {
                    Timber.tag("Referrer").e("Service disconnected")
                }
            })
        } catch (e: Exception) {
            e.recordException()
        }
    }
}
