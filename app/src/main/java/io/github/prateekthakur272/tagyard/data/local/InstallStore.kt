package io.github.prateekthakur272.tagyard.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.prateekthakur272.tagyard.domain.model.InstallRecord
import io.github.prateekthakur272.tagyard.domain.repository.InstallRecordRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

@Singleton
class InstallStore @Inject constructor(
    @ApplicationContext context: Context,
) : InstallRecordRepository {
    private val prefs = context.getSharedPreferences("installs", Context.MODE_PRIVATE)

    override fun records(): Map<String, InstallRecord> = prefs.all.mapNotNull { (key, value) ->
        if (!key.startsWith(RECORD)) return@mapNotNull null
        decode(value as? String)?.let { it.appId to it }
    }.toMap()

    override fun savePending(sessionId: Int, record: InstallRecord) =
        prefs.edit { putString(PENDING + sessionId, encode(record)) }

    override fun pending(sessionId: Int): InstallRecord? = decode(prefs.getString(PENDING + sessionId, null))

    override fun finish(sessionId: Int, success: Boolean) {
        val record = pending(sessionId)
        prefs.edit {
            remove(PENDING + sessionId)
            if (success && record != null) putString(RECORD + record.appId, encode(record))
        }
    }

    override val changes: Flow<Unit> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> trySend(Unit) }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    // None of these values can contain a newline.
    private fun encode(r: InstallRecord) =
        listOf(r.appId, r.packageName, r.tag, r.versionCode, r.versionName.orEmpty()).joinToString("\n")

    private fun decode(text: String?): InstallRecord? {
        val parts = text?.split("\n") ?: return null
        if (parts.size != 5) return null
        return InstallRecord(
            parts[0], parts[1], parts[2], parts[3].toLongOrNull() ?: return null,
            parts[4].ifEmpty { null },
        )
    }

    private companion object {
        const val RECORD = "record:"
        const val PENDING = "pending:"
    }
}
