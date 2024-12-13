package com.football.common.extensions

import android.util.Log
import com.football.common.result.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.retryWhen

fun <T : Any> Flow<Result<T>>.execute(
) =
    retryWhen { cause, attempt ->
        false
        //handleRetry(cause, attempt)
    }
        .flowOn(Dispatchers.IO)
        .catch {
            Log.e("FlowError: ",it.localizedMessage )
            emit(Result.Error(it))

        }
