package com.football.network.retrofit

import android.util.Log
import com.football.common.result.NoInternetException
import com.football.common.result.Result
import okhttp3.Request
import okio.Timeout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class ResultCall<T>(val delegate: Call<T>) : Call<Result<T>> {

    override fun enqueue(callback: Callback<Result<T>>) {
        delegate.enqueue(object : Callback<T> {
            override fun onResponse(call: Call<T>, response: Response<T>) {
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        callback.onResponse(
                            this@ResultCall,
                            Response.success(Result.Success(body))
                        )
                    } else {
                        callback.onResponse(
                            this@ResultCall,
                            Response.success(Result.Error(RuntimeException("Response body is null")))
                        )
                    }
                } else {
                    callback.onResponse(
                        this@ResultCall,
                        Response.success(Result.Error(HttpException(response)))
                    )
                }
            }

            override fun onFailure(call: Call<T>, t: Throwable) {

                val error = when (t) {
                    is NoInternetException -> NoInternetException() // Internet is OFF
                    is HttpException -> RuntimeException("Something went wrong!", t)
                    else -> RuntimeException(t.localizedMessage, t)
                }

                callback.onFailure(
                    this@ResultCall,
                    error
                )
            }
        })
    }

    override fun execute(): Response<Result<T>> {

        return try {
            val response = delegate.execute()
            val result = if (response.isSuccessful) {
                response.body()?.let { Result.Success(it) }
                    ?: Result.Error(RuntimeException("Response body is null"))
            } else {
                Result.Error(HttpException(response))
            }

            Response.success(result)

        } catch (e: IOException) {
            Response.success(Result.Error(NoInternetException()))
        } catch (e: Exception) {
            Response.success(Result.Error(e))
        }
    }

    override fun isExecuted(): Boolean = delegate.isExecuted
    override fun cancel() = delegate.cancel()
    override fun isCanceled(): Boolean = delegate.isCanceled
    override fun clone(): Call<Result<T>> = ResultCall(delegate.clone())
    override fun request(): Request = delegate.request()
    override fun timeout(): Timeout = delegate.timeout()
}
