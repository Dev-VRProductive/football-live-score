/*
 * Copyright 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.football.analytics

import com.football.common.network.Dispatcher
import com.football.common.network.NiaDispatchers
import com.football.common.network.di.ApplicationScope
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent
import com.mixpanel.android.mpmetrics.MixpanelAPI
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.json.JSONObject
import timber.log.Timber
import javax.inject.Inject

/**
 * Production-grade implementation of `AnalyticsHelper` which asynchronously logs events
 * to both Firebase Analytics (GA4) and Mixpanel.
 *
 * Runs non-blocking on [ioDispatcher] and catches all exceptions to prevent SDK failures
 * from disrupting the UI thread or user interactions.
 */
internal class AnalyticsHelperImpl @Inject constructor(
    private val firebaseAnalytics: FirebaseAnalytics,
    private val mixpanel: MixpanelAPI,
    @ApplicationScope private val scope: CoroutineScope,
    @Dispatcher(NiaDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : AnalyticsHelper {

    override fun logEvent(event: AnalyticsEvent) {
        scope.launch(ioDispatcher) {
            try {
                Timber.d("Sending To Analytics: ${event.type} : Properties: ${event.extras}")

                // 1. Firebase Analytics (GA4)
                try {
                    firebaseAnalytics.logEvent(event.type.take(40)) {
                        for (extra in event.extras) {
                            param(
                                key = extra.key.take(40),
                                value = extra.value.take(100),
                            )
                        }
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Firebase Analytics logging failed for event: ${event.type}")
                }

                // 2. Mixpanel Ingestion
                try {
                    val json = JSONObject()
                    for (extra in event.extras) {
                        json.put(extra.key.take(40), extra.value.take(100))
                    }
                    mixpanel.track(event.type, json)
                } catch (e: Exception) {
                    Timber.e(e, "Mixpanel tracking failed for event: ${event.type}")
                }
            } catch (t: Throwable) {
                Timber.e(t, "Unexpected error in analytics dispatch: ${event.type}")
            }
        }
    }
}
