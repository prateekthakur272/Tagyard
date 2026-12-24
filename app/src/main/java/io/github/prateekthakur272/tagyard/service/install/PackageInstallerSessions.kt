package io.github.prateekthakur272.tagyard.service.install

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.prateekthakur272.tagyard.domain.model.InstallRecord
import io.github.prateekthakur272.tagyard.domain.repository.InstallRecordRepository
import java.io.File
import javax.inject.Inject
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ensureActive

/** One APK through the system's [PackageInstaller]. */
class PackageInstallerSessions @Inject constructor(
    @ApplicationContext private val context: Context,
    private val records: InstallRecordRepository,
    private val events: InstallEvents,
) {
    /** Returns once the system reports a final status; cancelling withdraws the session. */
    suspend fun commit(file: File, record: InstallRecord) {
        val installer = context.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            setAppPackageName(record.packageName)
            setSize(file.length())
        }
        val sessionId = installer.createSession(params)
        val done = CompletableDeferred<Unit>()
        events.sessions[sessionId] = done
        try {
            installer.openSession(sessionId).use { session ->
                session.openWrite("base.apk", 0, file.length()).use { output ->
                    file.inputStream().use { it.copyTo(output) }
                    session.fsync(output)
                }
                records.savePending(sessionId, record)
                val mutable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
                val status = PendingIntent.getBroadcast(
                    context,
                    sessionId,
                    Intent(context, InstallStatusReceiver::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or mutable,
                )
                coroutineContext.ensureActive()
                session.commit(status.intentSender)
            }
            done.await()
        } catch (e: Exception) {
            // Covers cancellation too: withdraw the session and forget the pending record.
            runCatching { installer.abandonSession(sessionId) }
            records.finish(sessionId, success = false)
            throw e
        } finally {
            events.sessions.remove(sessionId)
        }
    }
}
