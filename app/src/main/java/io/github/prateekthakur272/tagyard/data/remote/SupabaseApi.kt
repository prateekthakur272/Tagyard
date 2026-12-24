package io.github.prateekthakur272.tagyard.data.remote

import io.github.prateekthakur272.tagyard.data.remote.dto.AppRowDto
import io.github.prateekthakur272.tagyard.data.remote.dto.ProfileRowDto
import retrofit2.http.GET
import retrofit2.http.Query

/** The same public, read-only tables the marketplace website reads. */
interface SupabaseApi {
    @GET("apps")
    suspend fun apps(@Query("select") select: String = "repo,releases,marketplace"): List<AppRowDto>

    @GET("owner_profile")
    suspend fun profile(
        @Query("select") select: String = "data",
        @Query("limit") limit: Int = 1,
    ): List<ProfileRowDto>
}
