package io.github.prateekthakur272.tagyard.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.prateekthakur272.tagyard.domain.repository.SettingsRepository
import io.github.prateekthakur272.tagyard.domain.service.FileExporter
import io.github.prateekthakur272.tagyard.domain.service.UpdateNotifier
import io.github.prateekthakur272.tagyard.service.PlatformService
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
    private val notifier: UpdateNotifier,
    exporter: FileExporter,
    val platform: PlatformService,
) : ViewModel() {
    val settings = repository.settings
    val hasDefaultFolder = exporter.hasDefaultFolder

    fun setNotifications(enabled: Boolean) {
        repository.update { it.copy(updateNotifications = enabled) }
        if (!enabled) notifier.clear()
    }

    fun setSaveCopies(enabled: Boolean) = repository.update { it.copy(saveApkCopies = enabled) }

    /** Null returns to the default folder. */
    fun setFolder(folder: Uri?) {
        folder?.let(platform::keepFolderAccess)
        repository.update {
            val next = it.copy(saveFolder = folder?.toString())
            // Without any folder there is nowhere to put copies.
            if (next.saveFolder == null && !hasDefaultFolder) next.copy(saveApkCopies = false) else next
        }
    }
}
