package io.github.prateekthakur272.tagyard.service.install

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import androidx.core.content.IntentCompat
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import io.github.prateekthakur272.tagyard.domain.model.InstallFailure
import io.github.prateekthakur272.tagyard.domain.model.InstallState
import io.github.prateekthakur272.tagyard.domain.repository.InstallRecordRepository

class InstallStatusReceiver : BroadcastReceiver() {
    // @AndroidEntryPoint can't be used from Kotlin here: there is no super.onReceive to call.
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Dependencies {
        fun records(): InstallRecordRepository
        fun events(): InstallEvents
    }

    override fun onReceive(context: Context, intent: Intent) {
        val sessionId = intent.getIntExtra(PackageInstaller.EXTRA_SESSION_ID, -1)
        val dependencies = EntryPointAccessors.fromApplication(context.applicationContext, Dependencies::class.java)
        val records = dependencies.records()
        val events = dependencies.events()
        val appId = records.pending(sessionId)?.appId ?: return
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)

        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            val confirm = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_INTENT, Intent::class.java) ?: return
            events.confirmations[appId] = confirm
            events.set(appId, InstallState.AwaitingConfirmation)
            return
        }

        val success = status == PackageInstaller.STATUS_SUCCESS
        records.finish(sessionId, success)
        val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
        events.set(
            appId,
            when {
                success || status == PackageInstaller.STATUS_FAILURE_ABORTED -> null
                else -> InstallState.Failed(failure(status, message), message)
            },
        )
        events.sessions.remove(sessionId)?.complete(Unit)
    }

    private fun failure(status: Int, message: String?) = when {
        status == PackageInstaller.STATUS_FAILURE_CONFLICT ||
            message?.contains("UPDATE_INCOMPATIBLE") == true ||
            message?.contains("signatures do not match") == true -> InstallFailure.SIGNATURE_CONFLICT
        status == PackageInstaller.STATUS_FAILURE_INCOMPATIBLE -> InstallFailure.INCOMPATIBLE
        status == PackageInstaller.STATUS_FAILURE_STORAGE -> InstallFailure.STORAGE
        status == PackageInstaller.STATUS_FAILURE_INVALID -> InstallFailure.INVALID_APK
        else -> InstallFailure.OTHER
    }
}
