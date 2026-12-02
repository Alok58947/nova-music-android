package com.novamusic.app.di

import android.content.Context
import com.novamusic.app.BuildConfig
import com.novamusic.app.data.providers.jamendo.JamendoApi
import com.novamusic.app.data.providers.openverse.OpenverseApi
import com.novamusic.app.data.providers.radio.RadioBrowserApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType.Companion.toMediaType

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val USER_AGENT =
        "NOVA-MUSIC/1.0 (Android music player; +https://github.com/Alok58947/nova-music-android)"

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(@ApplicationContext context: Context): OkHttpClient {
        val cache = Cache(context.cacheDir.resolve("nova_http"), 20L * 1024 * 1024)
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
        return OkHttpClient.Builder()
            .cache(cache)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .callTimeout(75, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .followRedirects(true)
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header("User-Agent", USER_AGENT)
                        .build()
                )
            }
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideRadioApi(client: OkHttpClient, json: Json): RadioBrowserApi =
        retrofit("https://de1.api.radio-browser.info/", client, json).create(RadioBrowserApi::class.java)

    @Provides
    @Singleton
    fun provideOpenverseApi(client: OkHttpClient, json: Json): OpenverseApi =
        retrofit("https://api.openverse.org/", client, json).create(OpenverseApi::class.java)

    @Provides
    @Singleton
    fun provideJamendoApi(client: OkHttpClient, json: Json): JamendoApi =
        retrofit("https://api.jamendo.com/", client, json).create(JamendoApi::class.java)

    private fun retrofit(baseUrl: String, client: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
}
