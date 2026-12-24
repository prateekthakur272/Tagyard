package io.github.prateekthakur272.tagyard.domain.model

data class Settings(
    val updateNotifications: Boolean = true,
    /** Keep a copy of every APK that is installed or updated. */
    val saveApkCopies: Boolean = false,
    /** A folder the user picked (a URI), or null for the default. */
    val saveFolder: String? = null,
)

/** The outcome of copying an APK to the user's files. */
data class SaveResult(val fileName: String, val saved: Boolean)
