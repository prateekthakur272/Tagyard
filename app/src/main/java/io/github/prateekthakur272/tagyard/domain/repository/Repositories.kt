package io.github.prateekthakur272.tagyard.domain.repository

import io.github.prateekthakur272.tagyard.domain.model.Apk
import io.github.prateekthakur272.tagyard.domain.model.Catalog
import io.github.prateekthakur272.tagyard.domain.model.InstallRecord
import io.github.prateekthakur272.tagyard.domain.model.Settings
import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface CatalogRepository {
    /** The last successfully loaded catalog, or null. Never touches the network. */
    suspend fun cached(): Catalog?

    /** Loads from the network and caches. Throws on failure. */
    suspend fun refresh(): Catalog
}

interface SettingsRepository {
    val settings: StateFlow<Settings>
    fun update(change: (Settings) -> Settings)
}

/** Which updates the user has already been told about. */
interface AnnouncedUpdatesRepository {
    fun announced(): Set<String>
    fun save(keys: Set<String>)
}

interface ApkRepository {
    /**
     * Writes [apk] to [target], reporting 0..1 (null while the size is unknown).
     * Throws [java.io.IOException] if the whole file couldn't be fetched.
     */
    suspend fun download(apk: Apk, target: File, onProgress: (Float?) -> Unit)
}

/**
 * What Tagyard installed. A record is pending until the system reports success, and is
 * persisted so it survives the process dying mid-install (which a self-update always does).
 */
interface InstallRecordRepository {
    val changes: Flow<Unit>

    /** Successful installs, keyed by app id. */
    fun records(): Map<String, InstallRecord>
    fun savePending(sessionId: Int, record: InstallRecord)
    fun pending(sessionId: Int): InstallRecord?
    fun finish(sessionId: Int, success: Boolean)
}
