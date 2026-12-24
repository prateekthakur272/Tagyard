package io.github.prateekthakur272.tagyard.domain.model

/** What the device reports about an installed package. */
data class InstalledPackage(
    val packageName: String,
    val versionName: String?,
    val versionCode: Long,
)

/** What Tagyard itself installed, so updates don't depend on versionName matching the tag. */
data class InstallRecord(
    val appId: String,
    val packageName: String,
    val tag: String,
    val versionCode: Long,
    val versionName: String?,
)

sealed interface AppStatus {
    /** No APK of any release runs on this device. */
    data object Unsupported : AppStatus
    data class NotInstalled(val offer: Offer) : AppStatus
    data class Installed(val installed: InstalledPackage, val offer: Offer?) : AppStatus
    data class UpdateAvailable(val installed: InstalledPackage, val offer: Offer) : AppStatus
}

/** The build this status points at, if any runs on the device. */
val AppStatus.offer: Offer?
    get() = when (this) {
        is AppStatus.NotInstalled -> offer
        is AppStatus.UpdateAvailable -> offer
        is AppStatus.Installed -> offer
        AppStatus.Unsupported -> null
    }

data class AppListing(val app: App, val status: AppStatus)

sealed interface InstallState {
    /** [progress] is 0..1, or null while the size is unknown. */
    data class Downloading(val progress: Float?) : InstallState
    /** Downloaded and waiting for another install to finish. */
    data object Queued : InstallState
    data object Installing : InstallState
    data object AwaitingConfirmation : InstallState
    data class Failed(val reason: InstallFailure, val detail: String? = null) : InstallState
}

enum class InstallFailure {
    DOWNLOAD,
    INVALID_APK,
    WRONG_PACKAGE,
    SIGNATURE_CONFLICT,
    INCOMPATIBLE,
    STORAGE,
    OTHER,
}
