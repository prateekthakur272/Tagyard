package io.github.prateekthakur272.tagyard.service

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.DocumentsContract
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.prateekthakur272.tagyard.service.install.InstallEvents
import javax.inject.Inject

/**
 * The Android-typed services the UI needs. These hand out Intents rather than start them,
 * because only an Activity can show system screens reliably.
 */
interface PlatformService {
    fun canInstallApps(): Boolean

    /** The "install unknown apps" screen for Tagyard; null before Android 8. */
    fun installPermissionSettings(): Intent?

    /** The system's pending confirmation screen for an install, if any. */
    fun confirmationFor(appId: String): Intent?

    /** The runtime permission still needed to post notifications; null if none. */
    fun missingNotificationPermission(): String?

    fun launchIntent(packageName: String): Intent?
    fun uninstallIntent(packageName: String): Intent

    /** Tagyard's notification settings; null before Android 8. */
    fun notificationSettings(): Intent?

    /** Keeps write access to a folder the user picked, across restarts. */
    fun keepFolderAccess(folder: Uri)

    /** A readable name such as "Download/Apps". */
    fun folderName(folder: String): String
}

class AndroidPlatformService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val events: InstallEvents,
) : PlatformService {

    // Before Android 8 the setting is device-wide and the system installer asks for it itself.
    override fun canInstallApps(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()

    override fun installPermissionSettings(): Intent? =
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) null
        else Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, "package:${context.packageName}".toUri())

    override fun confirmationFor(appId: String): Intent? = events.confirmations[appId]

    override fun missingNotificationPermission(): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
        val permission = Manifest.permission.POST_NOTIFICATIONS
        val granted = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        return permission.takeUnless { granted }
    }

    override fun notificationSettings(): Intent? =
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) null
        else Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)

    override fun keepFolderAccess(folder: Uri) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                folder,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
        }
    }

    override fun folderName(folder: String): String = runCatching {
        val id = DocumentsContract.getTreeDocumentId(folder.toUri())
        id.substringAfter(':').ifEmpty { id.substringBefore(':') }
    }.getOrDefault("Chosen folder")

    override fun launchIntent(packageName: String): Intent? =
        context.packageManager.getLaunchIntentForPackage(packageName)

    override fun uninstallIntent(packageName: String): Intent =
        Intent(Intent.ACTION_DELETE, "package:$packageName".toUri())
}
