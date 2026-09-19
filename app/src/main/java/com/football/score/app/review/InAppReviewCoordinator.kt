package com.football.score.app.review

import androidx.activity.ComponentActivity
import com.football.common.extensions.recordException
import com.google.android.play.core.review.ReviewException
import com.google.android.play.core.review.ReviewInfo
import com.google.android.play.core.review.ReviewManager
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.firebase.crashlytics.FirebaseCrashlytics
import timber.log.Timber

/**
 * Owns the Play In-App Review flow end to end: requesting a [ReviewInfo], launching the review
 * dialog, and reporting completion. Extracted out of MainActivity so it's independently
 * constructible/testable instead of tangled into the Activity's field list.
 */
class InAppReviewCoordinator(
    private val activity: ComponentActivity,
    private val onReviewShown: () -> Unit
) {
    private lateinit var manager: ReviewManager
    private var inAppReview: ReviewInfo? = null

    /**
     * Requests review info from Play Core and, if granted, immediately launches the review flow.
     */
    fun requestReview() {
        try {
            manager = ReviewManagerFactory.create(activity)
            val request = manager.requestReviewFlow()
            request.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    inAppReview = task.result
                    showInAppReview()
                } else if (task.exception is ReviewException) {
                    Timber.tag("InAppReview")
                        .e((task.exception as ReviewException), "requestReviewFlow failed")
                }
            }
        } catch (e: Exception) {
            FirebaseCrashlytics.getInstance().recordException(e)
        }
    }

    private fun showInAppReview() {
        try {
            inAppReview?.let { reviewInfo ->
                val flow = manager.launchReviewFlow(activity, reviewInfo)
                flow.addOnCompleteListener {
                    // The API doesn't indicate whether the user actually reviewed — proceed
                    // regardless so the app doesn't keep re-prompting.
                    onReviewShown()
                }
            }
        } catch (e: Exception) {
            e.recordException()
        }
    }
}
