package com.football.common.extensions

import android.util.Log
import com.football.common.result.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.retryWhen
import timber.log.Timber

fun <T : Any> Flow<Result<T>>.execute(
) =
    retryWhen { cause, attempt ->
        false
        //handleRetry(cause, attempt)
    }
        .flowOn(Dispatchers.IO)
        .catch {
            Timber.d("FlowError: ${it.localizedMessage.toStringOrEmpty()}" )
            emit(Result.Error(it))

        }

fun <T : Any> callApiEveryMinute(canCall: Boolean = true,apiCall: suspend () -> Result<T>): Flow<Result<T>> {
    return flow {
        while (canCall) {
            try {
                val result = apiCall() // Make the API call
                emit(result) // Emit the API result
            } catch (e: Exception) {
                Timber.d("ApiCallError Error occurred: ${e.localizedMessage}")
                emit(Result.Error(e)) // Emit an error result if API fails
            }
            delay(60 * 1000L) // Wait for 1 minute before the next call
        }
    }.flowOn(Dispatchers.IO) // Use IO dispatcher for the API calls
        .catch { exception ->
            Timber.d("FlowError Caught an error: ${exception.localizedMessage}")
            emit(Result.Error(exception)) // Emit error in case of failure in flow
        }
}

fun isApiCallNotExpired(timeStamp: Long, time: Long): Boolean {
    val currentTime = System.currentTimeMillis()
    val elapsedTime = currentTime - timeStamp
    Timber.d("isApiCallExpired:  $elapsedTime $time")
    return elapsedTime >= time
}
