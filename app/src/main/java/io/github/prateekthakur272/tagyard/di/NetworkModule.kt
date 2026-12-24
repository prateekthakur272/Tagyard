package io.github.prateekthakur272.tagyard.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.prateekthakur272.tagyard.BuildConfig
import io.github.prateekthakur272.tagyard.data.remote.SupabaseApi
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun json(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    /** Carries no credentials: it also downloads APKs from GitHub. */
    @Provides
    @Singleton
    fun client(): OkHttpClient = OkHttpClient()

    @Provides
    @Singleton
    fun supabaseApi(client: OkHttpClient, json: Json): SupabaseApi {
        val authenticated = client.newBuilder()
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
                        .header("Authorization", "Bearer ${BuildConfig.SUPABASE_ANON_KEY}")
                        .build(),
                )
            }
            .build()
        // Retrofit needs a valid URL even when unconfigured; the repository reports that case.
        val host = BuildConfig.SUPABASE_URL.trimEnd('/').ifEmpty { "https://unconfigured.invalid" }
        return Retrofit.Builder()
            .baseUrl("$host/rest/v1/")
            .client(authenticated)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(SupabaseApi::class.java)
    }
}
