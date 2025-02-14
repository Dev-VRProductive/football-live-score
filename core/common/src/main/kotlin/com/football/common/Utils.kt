package com.football.common

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import android.util.Log
import com.football.common.extensions.formatDate
import com.google.firebase.crashlytics.FirebaseCrashlytics
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale


object Utils {
    fun generateDateSequenceAsLong(context: Context): List<Pair<String, String>> {
        val today = LocalDate.now(ZoneId.systemDefault())
        val tenDaysBefore = today.minusDays(5)
        val tenDaysAfter = today.plusDays(5)

        return generateSequence(tenDaysBefore) { it.plusDays(1) }
            .takeWhile { it <= tenDaysAfter }
            .map {
                Pair(
                    when (it) {
                        LocalDate.now(ZoneId.systemDefault()) -> context.getString(R.string.today)
                        LocalDate.now(ZoneId.systemDefault())
                            .minusDays(1) -> context.getString(R.string.yesterday)
                        LocalDate.now(ZoneId.systemDefault())
                            .plusDays(1) -> context.getString(R.string.tomorrow)
                        else -> it.formatDate(
                            "EEE dd MMM"
                        )
                    }, it.formatDate("yyyy-MM-dd")
                )
            }
            .toList()
    }

    fun isConnected(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false

        val currentNetwork: Network? = connectivityManager.activeNetwork
        val networkCapabilities = currentNetwork?.let { connectivityManager.getNetworkCapabilities(it) }

        Log.d("NetworkCapabilities:" ,"$networkCapabilities")

      return  networkCapabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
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


