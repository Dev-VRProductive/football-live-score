package com.football.common

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.google.firebase.crashlytics.FirebaseCrashlytics
import timber.log.Timber
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter


object Utils {
    fun generateDateSequenceAsLong(
        context: Context?,
        matchDate: String? = null
    ): List<Pair<String, String>> {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val referenceDate = if (matchDate?.isEmpty() == true) {
            LocalDate.now(ZoneId.systemDefault())
        } else {
            matchDate?.let { LocalDate.parse(it, formatter) }
                ?: LocalDate.now(ZoneId.systemDefault())
        }
        val startDate = referenceDate.minusDays(5)
        val endDate = referenceDate.plusDays(5)

        val today = LocalDate.now(ZoneId.systemDefault())

        return generateSequence(startDate) { it.plusDays(1) }
            .takeWhile { it <= endDate }
            .map { date ->
                val displayText = when {
                    context != null && date == today -> context.getString(R.string.today)
                    context != null && date == today.minusDays(1) -> context.getString(R.string.yesterday)
                    context != null && date == today.plusDays(1) -> context.getString(R.string.tomorrow)
                    else -> date.format(DateTimeFormatter.ofPattern("EEE dd MMM"))
                }
                displayText to date.format(formatter)
            }
            .toList()
    }

    fun getReadableMatchDate(context: Context?, matchDate: String?): String {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val referenceDate = if (matchDate.isNullOrEmpty()) {
            LocalDate.now(ZoneId.systemDefault())
        } else {
            runCatching {
                LocalDate.parse(
                    matchDate,
                    formatter
                )
            }.getOrElse { LocalDate.now(ZoneId.systemDefault()) }
        }

        val today = LocalDate.now(ZoneId.systemDefault())

        return when {
            context != null && referenceDate == today -> context.getString(R.string.today)
            context != null && referenceDate == today.minusDays(1) -> context.getString(R.string.yesterday)
            context != null && referenceDate == today.plusDays(1) -> context.getString(R.string.tomorrow)
            else -> referenceDate.format(DateTimeFormatter.ofPattern("EEE dd MMM"))
        }
    }

    fun isTodayDate(matchDate: String?): Boolean {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val referenceDate = if (matchDate.isNullOrEmpty()) {
            LocalDate.now(ZoneId.systemDefault())
        } else {
            runCatching {
                LocalDate.parse(
                    matchDate,
                    formatter
                )
            }.getOrElse { LocalDate.now(ZoneId.systemDefault()) }
        }

        val today = LocalDate.now(ZoneId.systemDefault())
        return referenceDate == today
    }

    fun isConnected(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false

        val currentNetwork: Network? = connectivityManager.activeNetwork
        val networkCapabilities =
            currentNetwork?.let { connectivityManager.getNetworkCapabilities(it) }

        Timber.d("NetworkCapabilities:$networkCapabilities")

        return networkCapabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    }

    fun logNonFatalException(e: Throwable) {
        runCatching {
            FirebaseCrashlytics.getInstance().recordException(e)
        }.onFailure {
            Timber.d("Firebase record exception failed")
        }
    }
}


