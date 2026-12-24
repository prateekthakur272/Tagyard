package io.github.prateekthakur272.tagyard.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.core.content.pm.PackageInfoCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.prateekthakur272.tagyard.domain.model.InstalledPackage
import io.github.prateekthakur272.tagyard.domain.service.PackageService
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class AndroidPackageService @Inject constructor(
    @ApplicationContext private val context: Context,
) : PackageService {

    override val changes: Flow<Unit> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(Unit)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        awaitClose { context.unregisterReceiver(receiver) }
    }

    override fun find(packageName: String): InstalledPackage? = try {
        context.packageManager.getPackageInfo(packageName, 0).toInstalledPackage()
    } catch (e: PackageManager.NameNotFoundException) {
        null
    }

    override fun inspect(apk: File): InstalledPackage? =
        context.packageManager.getPackageArchiveInfo(apk.path, 0)?.toInstalledPackage()

    private fun PackageInfo.toInstalledPackage() =
        InstalledPackage(packageName, versionName, PackageInfoCompat.getLongVersionCode(this))
}
