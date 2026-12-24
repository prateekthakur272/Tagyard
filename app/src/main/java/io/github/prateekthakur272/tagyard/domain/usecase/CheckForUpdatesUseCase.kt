package io.github.prateekthakur272.tagyard.domain.usecase

import io.github.prateekthakur272.tagyard.domain.model.AppStatus
import io.github.prateekthakur272.tagyard.domain.repository.AnnouncedUpdatesRepository
import io.github.prateekthakur272.tagyard.domain.repository.CatalogRepository
import io.github.prateekthakur272.tagyard.domain.repository.SettingsRepository
import io.github.prateekthakur272.tagyard.domain.service.UpdateNotifier
import javax.inject.Inject

/** Notifies when there is an update the user hasn't been told about yet. */
class CheckForUpdatesUseCase @Inject constructor(
    private val catalog: CatalogRepository,
    private val getListings: GetAppListingsUseCase,
    private val announced: AnnouncedUpdatesRepository,
    private val notifier: UpdateNotifier,
    private val settings: SettingsRepository,
) {
    /** Throws if the catalog can't be loaded. */
    suspend operator fun invoke() {
        if (!settings.settings.value.updateNotifications) return
        val updates = getListings(catalog.refresh().apps).filter { it.status is AppStatus.UpdateAvailable }
        val keys = updates.map { listing ->
            val status = listing.status as AppStatus.UpdateAvailable
            "${listing.app.id}@${status.offer.release.tag}"
        }.toSet()
        if (keys.isEmpty()) {
            notifier.clear()
            announced.save(keys)
        } else if ((keys - announced.announced()).isNotEmpty()) {
            // Not saved when blocked, so it is announced once permission is granted.
            if (notifier.show(updates)) announced.save(keys)
        }
    }
}
