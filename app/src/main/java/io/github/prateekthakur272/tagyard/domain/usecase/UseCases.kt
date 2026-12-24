package io.github.prateekthakur272.tagyard.domain.usecase

import io.github.prateekthakur272.tagyard.domain.model.App
import io.github.prateekthakur272.tagyard.domain.model.AppListing
import io.github.prateekthakur272.tagyard.domain.model.AppStatus
import io.github.prateekthakur272.tagyard.domain.model.Offer
import io.github.prateekthakur272.tagyard.domain.model.offer
import io.github.prateekthakur272.tagyard.domain.repository.InstallRecordRepository
import io.github.prateekthakur272.tagyard.domain.rules.StatusResolver
import io.github.prateekthakur272.tagyard.domain.service.AppInstaller
import io.github.prateekthakur272.tagyard.domain.service.Device
import io.github.prateekthakur272.tagyard.domain.service.PackageService
import javax.inject.Inject

/** Joins the catalog with what is installed on this device. */
class GetAppListingsUseCase @Inject constructor(
    private val installs: InstallRecordRepository,
    private val packages: PackageService,
    private val device: Device,
) {
    operator fun invoke(apps: List<App>): List<AppListing> {
        val records = installs.records()
        return apps.map { app ->
            val record = records[app.id]
            val packageName = app.packageName ?: record?.packageName
            val present = packageName?.let(packages::find)
            AppListing(app, StatusResolver.resolve(app, present, record, device.abis))
        }
    }
}

enum class SortOrder { RECENT, POPULAR, NAME }

class SearchAppsUseCase @Inject constructor() {
    operator fun invoke(
        listings: List<AppListing>,
        query: String,
        category: String?,
        sort: SortOrder,
    ): List<AppListing> {
        val q = query.trim()
        val matches = listings.filter { (app, _) ->
            (category == null || app.category == category) &&
                (q.isEmpty() || (listOf(app.name, app.tagline, app.description) + app.tags)
                    .any { it.contains(q, ignoreCase = true) })
        }
        return when (sort) {
            SortOrder.RECENT -> matches.sortedByDescending { it.app.updatedAt }
            SortOrder.POPULAR -> matches.sortedByDescending { it.app.downloads }
            SortOrder.NAME -> matches.sortedBy { it.app.name.lowercase() }
        }
    }
}

/** Installs the latest compatible build, or a specific [Offer] from the version history. */
class InstallAppUseCase @Inject constructor(
    private val installer: AppInstaller,
    private val installs: InstallRecordRepository,
) {
    operator fun invoke(listing: AppListing, offer: Offer? = null) {
        val target = offer ?: listing.status.offer ?: return
        installer.install(listing.app.id, target, expectedPackage(listing))
    }

    /** Only saves the APK to the user's files. */
    fun save(listing: AppListing) {
        val target = listing.status.offer ?: return
        installer.save(listing.app.id, target, expectedPackage(listing))
    }

    private fun expectedPackage(listing: AppListing) =
        listing.app.packageName ?: installs.records()[listing.app.id]?.packageName
}
