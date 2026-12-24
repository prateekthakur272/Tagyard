package io.github.prateekthakur272.tagyard.data.repository

import android.content.Context
import android.util.AtomicFile
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.prateekthakur272.tagyard.BuildConfig
import io.github.prateekthakur272.tagyard.data.mapper.toDomain
import io.github.prateekthakur272.tagyard.data.remote.SupabaseApi
import io.github.prateekthakur272.tagyard.data.remote.dto.AppRowDto
import io.github.prateekthakur272.tagyard.data.remote.dto.ProfileRowDto
import io.github.prateekthakur272.tagyard.domain.model.Catalog
import io.github.prateekthakur272.tagyard.domain.repository.CatalogRepository
import java.io.File
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException

class SupabaseCatalogRepository @Inject constructor(
    @ApplicationContext context: Context,
    private val api: SupabaseApi,
    private val json: Json,
) : CatalogRepository {
    private val cache = AtomicFile(File(context.filesDir, "catalog.json"))

    @Serializable
    private data class Snapshot(val apps: List<AppRowDto>, val profile: List<ProfileRowDto>)

    override suspend fun cached(): Catalog? = withContext(Dispatchers.IO) {
        runCatching { json.decodeFromString<Snapshot>(cache.readFully().decodeToString()).toCatalog() }.getOrNull()
    }

    override suspend fun refresh(): Catalog = withContext(Dispatchers.IO) {
        check(BuildConfig.SUPABASE_URL.isNotEmpty() && BuildConfig.SUPABASE_ANON_KEY.isNotEmpty()) {
            "This build has no backend configured. Add tagyard.properties and rebuild."
        }
        val apps = try {
            api.apps()
        } catch (e: HttpException) {
            throw IOException("Server error ${e.code()}", e)
        }
        // The developer page is optional; its failure must not hide the apps.
        val profile = try {
            api.profile()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyList()
        }
        val snapshot = Snapshot(apps, profile)
        save(snapshot)
        snapshot.toCatalog()
    }

    private fun Snapshot.toCatalog() =
        Catalog(apps.mapNotNull { it.toDomain() }, profile.firstOrNull()?.data?.toDomain())

    private fun save(snapshot: Snapshot) {
        val stream = runCatching { cache.startWrite() }.getOrNull() ?: return
        try {
            stream.write(json.encodeToString(Snapshot.serializer(), snapshot).encodeToByteArray())
            cache.finishWrite(stream)
        } catch (e: IOException) {
            cache.failWrite(stream)
        }
    }
}
