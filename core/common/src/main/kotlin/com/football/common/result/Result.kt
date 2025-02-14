package com.football.common.result

import com.football.common.R
import kotlinx.serialization.Serializable
import java.io.IOException


@Serializable
sealed class Result<out R> {
    @Serializable
    data class Success<out T>(val data: T) : Result<T>()
    @Serializable
    data class Loading<out T>(val type:String="") : Result<T>()
    data class Error(val exception: Throwable) : Result<Nothing>()
}
class NoInternetException : IOException("No Internet Connection")

fun <T> Result<T>.successOr(fallback: T): T {
    return (this as? Result.Success<T>)?.data ?: fallback
}