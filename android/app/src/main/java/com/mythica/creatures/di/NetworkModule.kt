package com.mythica.creatures.di

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.mythica.creatures.BuildConfig
import com.mythica.creatures.data.remote.ClaudeApi
import com.mythica.creatures.data.remote.OpenAiApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides @Singleton @Named("anthropicApiKey")
    fun provideAnthropicKey(): String = BuildConfig.ANTHROPIC_API_KEY

    @Provides @Singleton @Named("openAiApiKey")
    fun provideOpenAiKey(): String = BuildConfig.OPENAI_API_KEY

    @Provides @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true; isLenient = true }

    private fun logger() = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
        else HttpLoggingInterceptor.Level.NONE
    }

    @Provides @Singleton @Named("download")
    fun provideDownloadClient(): OkHttpClient =
        OkHttpClient.Builder()
            .callTimeout(60, TimeUnit.SECONDS)
            .build()

    @Provides @Singleton @Named("claude")
    fun provideClaudeClient(@Named("anthropicApiKey") key: String): OkHttpClient =
        OkHttpClient.Builder()
            .callTimeout(60, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .apply { if (key.isNotBlank()) header("x-api-key", key) }
                    .header("content-type", "application/json")
                    .build()
                chain.proceed(req)
            }
            .addInterceptor(logger())
            .build()

    @Provides @Singleton @Named("openai")
    fun provideOpenAiClient(@Named("openAiApiKey") key: String): OkHttpClient =
        OkHttpClient.Builder()
            .callTimeout(120, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .apply { if (key.isNotBlank()) header("Authorization", "Bearer $key") }
                    .header("content-type", "application/json")
                    .build()
                chain.proceed(req)
            }
            .addInterceptor(logger())
            .build()

    @Provides @Singleton
    fun provideClaudeApi(
        @Named("claude") client: OkHttpClient,
        json: Json,
    ): ClaudeApi = Retrofit.Builder()
        .baseUrl(ClaudeApi.BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(ClaudeApi::class.java)

    @Provides @Singleton
    fun provideOpenAiApi(
        @Named("openai") client: OkHttpClient,
        json: Json,
    ): OpenAiApi = Retrofit.Builder()
        .baseUrl(OpenAiApi.BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(OpenAiApi::class.java)
}
