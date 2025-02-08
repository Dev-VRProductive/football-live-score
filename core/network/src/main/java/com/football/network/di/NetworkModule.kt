package com.football.network.di

import android.content.Context
import android.util.Log
import androidx.core.os.trace
import coil.ImageLoader
import coil.decode.SvgDecoder
import coil.util.DebugLogger
import com.football.network.BuildConfig
import com.football.network.demo.DemoAssetManager
import com.football.network.retrofit.endpoint.TOKEN
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor{
        return HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY)
    }


    @Provides
    @Singleton
    fun providesNetworkJson(): Json = Json {
        ignoreUnknownKeys = true
    }
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {

        return OkHttpClient().newBuilder()
            .addInterceptor(AppCheckInterceptor()) // Add your custom interceptor
            .connectTimeout(10000L, TimeUnit.MILLISECONDS)
            .readTimeout(10000L, TimeUnit.MILLISECONDS)
            .writeTimeout(10000L, TimeUnit.MILLISECONDS)
            .build()
    }

    class AppCheckInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()

            /* // Synchronously get App Check Token
             val task = Firebase.appCheck.getAppCheckToken(false)
             val token = try {
                 Tasks.await(task).token
             } catch (e: Exception) {
                 Log.e( "FirebaseAppCheck:  ",e.localizedMessage)
                 "" // Handle error or return empty
             }*/
            Log.d("API_Logger", "Request URL: ${request.url}")
            Log.d("API_Logger", "Request Method: ${request.method}")
            Log.d("API_Logger", "Request Headers: ${request.headers}")
            // Add headers to the request
            val newRequest = request.newBuilder()
                .addHeader("x-rapidapi-key", TOKEN)
                .addHeader("x-rapidapi-host", "v3.football.api-sports.io")
                //.addHeader("X-Firebase-AppCheck", token)
                .build()
            Log.d("API_Logger", "Headers: ${newRequest.headers}")

            return chain.proceed(newRequest)
        }
    }

    @Provides
    @Singleton
    fun providesDemoAssetManager(
        @ApplicationContext context: Context,
    ): DemoAssetManager = DemoAssetManager(context.assets::open)

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder().create()
    }

    @Provides
    @Singleton
    fun okHttpCallFactory(): Call.Factory = trace("NiaOkHttpClient") {
        OkHttpClient.Builder()
            .addInterceptor(
                HttpLoggingInterceptor()
                    .apply {
                        if (BuildConfig.DEBUG) {
                            setLevel(HttpLoggingInterceptor.Level.BODY)
                        }
                    },
            )
            .build()
    }

   /* @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient,gson: Gson): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BACKEND_URL)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .client(OkHttpClient().newBuilder().addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
                .connectTimeout(10000L, TimeUnit.MILLISECONDS)
                .readTimeout(10000L, TimeUnit.MILLISECONDS)
                .writeTimeout(10000L, TimeUnit.MILLISECONDS).build())
             .addCallAdapterFactory(ResultCallAdapterFactory())
            .client(client)
            .build()
    }
*//*
    @Provides
    @Singleton
    fun provideNewsApi(retrofit: Retrofit): RetrofitNiaNetworkApi {
        return retrofit.create(RetrofitNiaNetworkApi::class.java)
    }*/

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
            .respectCacheHeaders(false)
            .apply {
                logger(DebugLogger())
            }
            .build()
    }
}