package io.github.prateekthakur272.tagyard.domain.rules

import io.github.prateekthakur272.tagyard.domain.model.App
import io.github.prateekthakur272.tagyard.domain.model.AppStatus
import io.github.prateekthakur272.tagyard.domain.model.InstallRecord
import io.github.prateekthakur272.tagyard.domain.model.InstalledPackage
import io.github.prateekthakur272.tagyard.domain.model.Offer
import io.github.prateekthakur272.tagyard.domain.model.Release

object StatusResolver {

    /** Newest compatible stable release; pre-releases only if there is no stable one or asked for. */
    fun latestOffer(app: App, deviceAbis: List<String>, includePrereleases: Boolean = false): Offer? {
        val offers = app.releases.mapNotNull { release ->
            ApkSelector.select(release.apks, deviceAbis)?.let { Offer(release, it) }
        }
        if (includePrereleases) return offers.firstOrNull()
        return offers.firstOrNull { !it.release.prerelease } ?: offers.firstOrNull()
    }

    fun resolve(
        app: App,
        installed: InstalledPackage?,
        record: InstallRecord?,
        deviceAbis: List<String>,
    ): AppStatus {
        if (installed == null) {
            val offer = latestOffer(app, deviceAbis) ?: return AppStatus.Unsupported
            return AppStatus.NotInstalled(offer)
        }
        // The record is only trustworthy while the device still has the build we installed.
        val trusted = record?.takeIf {
            it.packageName == installed.packageName &&
                it.versionCode == installed.versionCode && it.versionName == installed.versionName
        }
        val current = trusted?.let { r -> app.releases.firstOrNull { it.tag == r.tag } }
        val offer = latestOffer(app, deviceAbis, includePrereleases = current?.prerelease == true)
            ?: return AppStatus.Installed(installed, null)

        val newer = if (trusted != null) {
            offer.release.tag != trusted.tag && isNewer(offer.release, trusted.tag, current)
        } else {
            val have = Version.parse(installed.versionName)
            val latest = Version.parse(offer.release.tag)
            have != null && latest != null && latest > have
        }
        return if (newer) AppStatus.UpdateAvailable(installed, offer)
        else AppStatus.Installed(installed, offer)
    }

    private fun isNewer(candidate: Release, currentTag: String, current: Release?): Boolean {
        val a = Version.parse(candidate.tag)
        val b = Version.parse(currentTag)
        if (a != null && b != null && a != b) return a > b
        val currentDate = current?.publishedAt ?: return false
        return (candidate.publishedAt ?: 0L) > currentDate
    }
}
