package com.football.common

import android.util.Log
import com.football.common.extensions.formatDate
import com.google.firebase.crashlytics.FirebaseCrashlytics
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale


object Utils {
    fun generateDateSequenceAsLong(): List<Pair<String, String>> {
        val today = LocalDate.now(ZoneId.systemDefault())
        val tenDaysBefore = today.minusDays(5)
        val tenDaysAfter = today.plusDays(5)

        return generateSequence(tenDaysBefore) { it.plusDays(1) }
            .takeWhile { it <= tenDaysAfter }
            .map {
                Pair(
                    when (it) {
                        LocalDate.now(ZoneId.systemDefault()) -> "Today"
                        LocalDate.now(ZoneId.systemDefault())
                            .minusDays(1) -> "Yesterday"
                        LocalDate.now(ZoneId.systemDefault())
                            .plusDays(1) -> "Tomorrow"
                        else -> it.formatDate(
                            "EEE dd MMM"
                        )
                    }, it.formatDate("yyyy-MM-dd")
                )
            }
            .toList()
    }

    fun getLocalCountry(): String = if (Locale.getDefault().displayCountry.isNotEmpty()) Locale.getDefault().displayCountry else "Brazil"
    fun logNonFatalException(e: Throwable) {
        runCatching {
            FirebaseCrashlytics.getInstance().recordException(e)
        }.onFailure {
            Log.d("Firebase"," record exception failed")
        }
    }
}


