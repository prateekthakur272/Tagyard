package io.github.prateekthakur272.tagyard.data.local

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.prateekthakur272.tagyard.domain.model.Settings
import io.github.prateekthakur272.tagyard.domain.repository.SettingsRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class SettingsStore @Inject constructor(
    @ApplicationContext context: Context,
) : SettingsRepository {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val state = MutableStateFlow(read())
    override val settings = state.asStateFlow()

    @Synchronized
    override fun update(change: (Settings) -> Settings) {
        val next = change(state.value)
        prefs.edit {
            putBoolean(NOTIFICATIONS, next.updateNotifications)
            putBoolean(COPIES, next.saveApkCopies)
            putString(FOLDER, next.saveFolder)
        }
        state.value = next
    }

    private fun read() = Settings(
        updateNotifications = prefs.getBoolean(NOTIFICATIONS, true),
        saveApkCopies = prefs.getBoolean(COPIES, false),
        saveFolder = prefs.getString(FOLDER, null),
    )

    private companion object {
        const val NOTIFICATIONS = "update_notifications"
        const val COPIES = "save_apk_copies"
        const val FOLDER = "save_folder"
    }
}
