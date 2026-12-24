package io.github.prateekthakur272.tagyard.domain.service

import io.github.prateekthakur272.tagyard.domain.model.AppListing
import io.github.prateekthakur272.tagyard.domain.model.InstallState
import io.github.prateekthakur272.tagyard.domain.model.InstalledPackage
import io.github.prateekthakur272.tagyard.domain.model.Offer
import io.github.prateekthakur272.tagyard.domain.model.SaveResult
import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/** The device's packages. */
interface PackageService {
    /** Emits whenever a package is added, replaced or removed. */
    val changes: Flow<Unit>
    fun find(packageName: String): InstalledPackage?

    /** Reads an APK file's own manifest; null if it isn't a valid APK. */
    fun inspect(apk: File): InstalledPackage?
}

interface AppInstaller {
    /** Keyed by app id. Absent means nothing is in progress. */
    val states: StateFlow<Map<String, InstallState>>

    /** Downloads and installs; [expectedPackage] rejects an APK of another app. */
    fun install(appId: String, offer: Offer, expectedPackage: String?)
    fun cancel(appId: String)

    /** Downloads to the user's files without installing. */
    fun save(appId: String, offer: Offer, expectedPackage: String?)

    /** One per attempted save, including the copies made during installs. */
    val saveResults: Flow<SaveResult>
}

/** The user's own files, outside Tagyard's private storage. */
interface FileExporter {
    /** Whether saving works without the user picking a folder first (Android 10+). */
    val hasDefaultFolder: Boolean

    /** [folder] as in Settings. Throws [java.io.IOException] if the copy can't be written. */
    fun saveApk(source: File, fileName: String, folder: String?)
}

interface UpdateNotifier {
    /** False if the user hasn't allowed notifications, so nothing was shown. */
    fun show(updates: List<AppListing>): Boolean
    fun clear()
}

interface Device {
    /** ABIs this device runs, most preferred first. */
    val abis: List<String>
}
