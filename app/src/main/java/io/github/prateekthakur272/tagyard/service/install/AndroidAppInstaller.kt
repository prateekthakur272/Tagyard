package io.github.prateekthakur272.tagyard.service.install

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.prateekthakur272.tagyard.di.ApplicationScope
import io.github.prateekthakur272.tagyard.domain.model.InstallFailure
import io.github.prateekthakur272.tagyard.domain.model.InstallRecord
import io.github.prateekthakur272.tagyard.domain.model.InstallState
import io.github.prateekthakur272.tagyard.domain.model.Offer
import io.github.prateekthakur272.tagyard.domain.model.SaveResult
import io.github.prateekthakur272.tagyard.domain.repository.ApkRepository
import io.github.prateekthakur272.tagyard.domain.repository.SettingsRepository
import io.github.prateekthakur272.tagyard.domain.service.AppInstaller
import io.github.prateekthakur272.tagyard.domain.service.FileExporter
import io.github.prateekthakur272.tagyard.domain.service.PackageService
import java.io.File
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private class InstallException(val reason: InstallFailure, detail: String? = null) : Exception(detail)

/** Download, verify, then hand over to the system installer. */
@Singleton
class AndroidAppInstaller @Inject constructor(
    @ApplicationContext context: Context,
    @ApplicationScope private val scope: CoroutineScope,
    private val apks: ApkRepository,
    private val packages: PackageService,
    private val sessions: PackageInstallerSessions,
    private val events: InstallEvents,
    private val settings: SettingsRepository,
    private val exporter: FileExporter,
) : AppInstaller {
    /** A channel, so a result waits for the screen instead of being dropped. */
    private val results = Channel<SaveResult>(Channel.BUFFERED)
    override val saveResults = results.receiveAsFlow()
    private val jobs = ConcurrentHashMap<String, Job>()

    /** One system confirmation dialog at a time. */
    private val commitLock = Mutex()
    private val directory = File(context.cacheDir, "apks").apply {
        deleteRecursively() // leftovers of an earlier process
        mkdirs()
    }

    override val states: StateFlow<Map<String, InstallState>> = events.states

    override fun install(appId: String, offer: Offer, expectedPackage: String?) =
        fetch(appId, offer, expectedPackage) { file, record ->
            if (settings.settings.value.saveApkCopies) export(appId, offer, file)
            events.set(appId, InstallState.Queued)
            commitLock.withLock {
                events.set(appId, InstallState.Installing)
                sessions.commit(file, record)
            }
        }

    override fun save(appId: String, offer: Offer, expectedPackage: String?) =
        fetch(appId, offer, expectedPackage) { file, _ ->
            export(appId, offer, file)
            events.set(appId, null)
        }

    /** A failed copy is reported but never stops an install. */
    private fun export(appId: String, offer: Offer, file: File) {
        // Release assets are often all called app-release.apk, so name by app and version.
        val name = safeName("$appId-${offer.release.tag}") + ".apk"
        val saved = runCatching { exporter.saveApk(file, name, settings.settings.value.saveFolder) }.isSuccess
        results.trySend(SaveResult(name, saved))
    }

    private fun safeName(text: String) = text.replace(Regex("[^A-Za-z0-9._-]"), "_")

    /** Downloads and verifies into the private cache, then runs [use]. */
    private fun fetch(
        appId: String,
        offer: Offer,
        expectedPackage: String?,
        use: suspend (File, InstallRecord) -> Unit,
    ) {
        if (jobs[appId]?.isActive == true) return
        events.set(appId, InstallState.Downloading(null))
        val job = scope.launch(Dispatchers.IO, start = CoroutineStart.LAZY) {
            val file = File(directory, "${safeName(appId)}.apk")
            try {
                download(appId, offer, file)
                use(file, verify(appId, offer, file, expectedPackage))
            } catch (e: CancellationException) {
                throw e
            } catch (e: InstallException) {
                events.set(appId, InstallState.Failed(e.reason, e.message))
            } catch (e: Exception) {
                events.set(appId, InstallState.Failed(InstallFailure.OTHER, e.message))
            } finally {
                file.delete()
            }
        }
        jobs[appId] = job
        job.start()
    }

    override fun cancel(appId: String) {
        jobs.remove(appId)?.cancel()
        events.set(appId, null)
    }

    private suspend fun download(appId: String, offer: Offer, file: File) {
        try {
            apks.download(offer.apk, file) { events.set(appId, InstallState.Downloading(it)) }
        } catch (e: IOException) {
            throw InstallException(InstallFailure.DOWNLOAD, e.message)
        }
    }

    /** Reads the APK's own manifest before the system sees it. */
    private fun verify(appId: String, offer: Offer, file: File, expectedPackage: String?): InstallRecord {
        val apk = packages.inspect(file) ?: throw InstallException(InstallFailure.INVALID_APK)
        if (expectedPackage != null && apk.packageName != expectedPackage) {
            throw InstallException(InstallFailure.WRONG_PACKAGE, "${apk.packageName} instead of $expectedPackage")
        }
        return InstallRecord(appId, apk.packageName, offer.release.tag, apk.versionCode, apk.versionName)
    }
}
