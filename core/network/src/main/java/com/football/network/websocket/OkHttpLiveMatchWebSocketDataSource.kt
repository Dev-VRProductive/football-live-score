package com.football.network.websocket

import android.content.Context
import com.football.model.LiveMatchUpdate
import com.football.network.BuildConfig
import com.football.network.datastore.RemoteUrlRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import timber.log.Timber
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OkHttpLiveMatchWebSocketDataSource @Inject constructor(
    private val okHttpClient: OkHttpClient,
    @ApplicationContext private val context: Context,
    private val remoteUrlRepository: RemoteUrlRepository
) : LiveMatchWebSocketDataSource {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val webSocketClient: OkHttpClient by lazy {
        okHttpClient.newBuilder()
            .pingInterval(25L, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    override fun observeLiveMatch(fixtureId: Long): Flow<LiveMatchUpdate> = flow {
        val appVersion = runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty().ifEmpty { "3.0.3" }

        val wsUrl = "${getWebSocketUrl(fixtureId)}&pkg=com.football.score.app&v=$appVersion"
        Timber.d("OkHttpLiveMatch: Connecting to WebSocket: $wsUrl")

        val request = Request.Builder()
            .url(wsUrl)
            .addHeader("F-App-Package", "com.football.score.app")
            .addHeader("F-App-Version", appVersion)
            .addHeader("Accept", "application/json")
            .build()

        emitAll(
            callbackFlow {
                val listener = object : WebSocketListener() {
                    override fun onOpen(webSocket: WebSocket, response: Response) {
                        Timber.d("OkHttpLiveMatch: WebSocket opened for fixture $fixtureId, code: ${response.code}")
                    }

                    override fun onMessage(webSocket: WebSocket, text: String) {
                        Timber.d("OkHttpLiveMatch: Received frame for fixture $fixtureId: $text")
                        try {
                            val update = json.decodeFromString<LiveMatchUpdate>(text)
                            trySend(update)
                        } catch (e: Throwable) {
                            Timber.e(e, "OkHttpLiveMatch: Failed to decode WebSocket frame: $text")
                        }
                    }

                    override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                        Timber.d("OkHttpLiveMatch: Server closing socket: $code / $reason")
                        webSocket.close(1000, null)
                        close()
                    }

                    override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                        Timber.w(t, "OkHttpLiveMatch: WebSocket failed for fixture $fixtureId (HTTP ${response?.code})")
                        close(t)
                    }

                    override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                        Timber.d("OkHttpLiveMatch: WebSocket closed: $code / $reason")
                        close()
                    }
                }

                val socket = webSocketClient.newWebSocket(request, listener)

                awaitClose {
                    Timber.d("OkHttpLiveMatch: Cancelling WebSocket for fixture $fixtureId")
                    socket.cancel()
                }
            }
        )
    }.retryWhen { cause, attempt ->
        Timber.w(cause, "OkHttpLiveMatch: Reconnecting fixture $fixtureId (attempt $attempt)")
        val backoff = (1000L * (1L shl attempt.coerceAtMost(3).toInt())).coerceAtMost(15000L)
        delay(backoff)
        true
    }

    private suspend fun getWebSocketUrl(fixtureId: Long): String {
        // api.format11.com currently fails the WebSocket upgrade (500) while the worker's
        // workers.dev host connects, so the socket uses workers.dev unless Remote Config's
        // LIVE_SOCKET_USE_WORKERS_DEV is "false". Unset reads as the repository's fallback, so true.
        val baseUrl = withContext(Dispatchers.IO) {
            val useWorkersDev = remoteUrlRepository.getString(USE_WORKERS_DEV_KEY).firstOrNull() != false.toString()
            if (useWorkersDev) WORKERS_DEV_URL
            else remoteUrlRepository.getString("BASE_URL").firstOrNull() ?: BuildConfig.BACKEND_URL
        }
        val trimmed = baseUrl.trim().trim('"', '\'').trimEnd('/')
        val wsBase = when {
            trimmed.startsWith("https://") -> trimmed.replaceFirst("https://", "wss://")
            trimmed.startsWith("http://") -> trimmed.replaceFirst("http://", "ws://")
            else -> "wss://$trimmed"
        }

        return if (wsBase.endsWith("/api")) {
            "$wsBase/fixtures/live?id=$fixtureId"
        } else {
            "$wsBase/api/fixtures/live?id=$fixtureId"
        }
    }

    private companion object {
        const val USE_WORKERS_DEV_KEY = "LIVE_SOCKET_USE_WORKERS_DEV"
        const val WORKERS_DEV_URL = "https://format11-fixtures.vrproductive.workers.dev"
    }
}
