package com.football.network.di

import android.content.Context
import androidx.compose.ui.util.trace
import coil.ImageLoader
import coil.decode.SvgDecoder
import coil.util.DebugLogger
import com.football.common.Utils
import com.football.common.extensions.toStringOrEmpty
import com.football.common.result.NoInternetException
import com.football.network.BuildConfig
import com.football.network.datastore.RemoteUrlRepository
import com.football.network.retrofit.endpoint.TOKEN
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Cache
import okhttp3.Call
import okhttp3.Dns
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import timber.log.Timber
import java.io.File
import java.net.Inet4Address
import java.net.InetAddress
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level =
                if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        @ApplicationContext context: Context,
        remoteUrlRepository: RemoteUrlRepository,
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {
        val ipv4Dns = object : Dns {
            override fun lookup(hostname: String): List<InetAddress> {
                return InetAddress.getAllByName(hostname).filter { it is Inet4Address }
            }
        }

        val cacheSize = 10L * 1024L * 1024L // 10 MB for API
        val cache = Cache(File(context.cacheDir, "http_cache"), cacheSize)

        // Fetch API Key once during initialization
        val dynamicApiKey = runBlocking {
            remoteUrlRepository.getString("API_FOOTBALL_API_KEY").firstOrNull() ?: ""
        }

        return OkHttpClient().newBuilder()
            .cache(cache)
            .addInterceptor(AppCheckInterceptor(context, dynamicApiKey))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15L, TimeUnit.SECONDS)
            .readTimeout(15L, TimeUnit.SECONDS)
            .writeTimeout(15L, TimeUnit.SECONDS)
            .dns(ipv4Dns)
            .build()
    }

    class AppCheckInterceptor(
        private val context: Context,
        private val apiKey: String
    ) : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            if (!Utils.isConnected(context)) {
                throw NoInternetException()
            }

            Timber.d("API_Logger Request URL: ${request.url}")
            Timber.d("API_Logger Request Method: ${request.method}")
            Timber.d("API_Logger Request Headers: ${request.headers}")
            val appVersion =
                context.packageManager.getPackageInfo(context.packageName, 0).versionName
            // Add headers to the request
            val newRequest = request.newBuilder()
                .addHeader("x-rapidapi-key", apiKey.ifEmpty { TOKEN })
                .addHeader("x-rapidapi-host", "v3.football.api-sports.io")
                .addHeader("F-App-Version", appVersion.toStringOrEmpty())
                .addHeader("F-App-Package", "com.football.score.app")
                //.addHeader("X-Firebase-AppCheck", token)
                .addHeader("Accept", "application/json")

                .build()
            Timber.d("API_Logger Headers: ${newRequest.headers}")

            return chain.proceed(newRequest)
        }
    }


    @Provides
    @Singleton
    fun okHttpCallFactory(
        @ApplicationContext context: Context,
        loggingInterceptor: HttpLoggingInterceptor
    ): Call.Factory = trace("NiaOkHttpClient") {
        val cacheSize = 50L * 1024L * 1024L // 50 MB
        val cache = Cache(File(context.cacheDir, "image_cache"), cacheSize)

        OkHttpClient.Builder()
            .cache(cache)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    /**
     * Since we're displaying SVGs in the app, Coil needs an ImageLoader which supports this
     * format. During Coil's initialization it will call `applicationContext.newImageLoader()` to
     * obtain an ImageLoader.
     *
     * @see <a href="https://github.com/coil-kt/coil/blob/main/coil-singleton/src/main/java/coil/Coil.kt">Coil</a>
     */
    @Provides
    @Singleton
    fun imageLoader(
        // We specifically request dagger.Lazy here, so that it's not instantiated from Dagger.
        okHttpCallFactory: dagger.Lazy<Call.Factory>,
        @ApplicationContext application: Context,
    ): ImageLoader = trace("NiaImageLoader") {
        ImageLoader.Builder(application)
            .callFactory { okHttpCallFactory.get() }
            .components { add(SvgDecoder.Factory()) }
            // Assume most content images are versioned urls
            // but some problematic images are fetching each time
            .crossfade(true)
            .respectCacheHeaders(false)
            .apply {
                logger(DebugLogger())
            }
            .build()
    }
}