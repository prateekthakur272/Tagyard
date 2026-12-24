package io.github.prateekthakur272.tagyard.data.local

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.prateekthakur272.tagyard.domain.repository.AnnouncedUpdatesRepository
import javax.inject.Inject

class AnnouncedUpdatesStore @Inject constructor(
    @ApplicationContext context: Context,
) : AnnouncedUpdatesRepository {
    private val prefs = context.getSharedPreferences("announced", Context.MODE_PRIVATE)

    override fun announced(): Set<String> = prefs.getStringSet(KEY, null).orEmpty().toSet()

    override fun save(keys: Set<String>) = prefs.edit { putStringSet(KEY, keys) }

    private companion object {
        const val KEY = "updates"
    }
}
