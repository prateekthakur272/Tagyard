package io.github.prateekthakur272.tagyard.domain

import io.github.prateekthakur272.tagyard.domain.model.Apk
import io.github.prateekthakur272.tagyard.domain.model.App
import io.github.prateekthakur272.tagyard.domain.model.AppListing
import io.github.prateekthakur272.tagyard.domain.model.Catalog
import io.github.prateekthakur272.tagyard.domain.model.InstallRecord
import io.github.prateekthakur272.tagyard.domain.model.InstalledPackage
import io.github.prateekthakur272.tagyard.domain.model.Release
import io.github.prateekthakur272.tagyard.domain.model.Settings
import io.github.prateekthakur272.tagyard.domain.repository.AnnouncedUpdatesRepository
import io.github.prateekthakur272.tagyard.domain.repository.CatalogRepository
import io.github.prateekthakur272.tagyard.domain.repository.InstallRecordRepository
import io.github.prateekthakur272.tagyard.domain.repository.SettingsRepository
import io.github.prateekthakur272.tagyard.domain.service.Device
import io.github.prateekthakur272.tagyard.domain.service.PackageService
import io.github.prateekthakur272.tagyard.domain.service.UpdateNotifier
import io.github.prateekthakur272.tagyard.domain.usecase.CheckForUpdatesUseCase
import io.github.prateekthakur272.tagyard.domain.usecase.GetAppListingsUseCase
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class CheckForUpdatesTest {
    private var latest = "v2.0.0"
    private var installedVersion = "1.0.0"
    private var allowed = true
    private var shown = 0
    private var saved = emptySet<String>()
    private val preferences = MutableStateFlow(Settings())

    private val check = CheckForUpdatesUseCase(
        catalog = object : CatalogRepository {
            override suspend fun cached(): Catalog? = null
            override suspend fun refresh(): Catalog {
                val release = Release(latest, latest, "", 0, false, listOf(Apk("a.apk", "", 1, 0)))
                val app = App(
                    "a", "A", "", "", null, emptyList(), null, null, emptyList(), "",
                    null, null, null, null, null, "p", listOf(release),
                )
                return Catalog(listOf(app), null)
            }
        },
        getListings = GetAppListingsUseCase(
            installs = object : InstallRecordRepository {
                override val changes = emptyFlow<Unit>()
                override fun records() = emptyMap<String, InstallRecord>()
                override fun savePending(sessionId: Int, record: InstallRecord) = Unit
                override fun pending(sessionId: Int): InstallRecord? = null
                override fun finish(sessionId: Int, success: Boolean) = Unit
            },
            packages = object : PackageService {
                override val changes = emptyFlow<Unit>()
                override fun find(packageName: String) = InstalledPackage("p", installedVersion, 1)
                override fun inspect(apk: File): InstalledPackage? = null
            },
            device = object : Device {
                override val abis = listOf("arm64-v8a")
            },
        ),
        announced = object : AnnouncedUpdatesRepository {
            override fun announced() = saved
            override fun save(keys: Set<String>) {
                saved = keys
            }
        },
        notifier = object : UpdateNotifier {
            override fun show(updates: List<AppListing>): Boolean {
                if (allowed) shown++
                return allowed
            }
            override fun clear() = Unit
        },
        settings = object : SettingsRepository {
            override val settings = preferences
            override fun update(change: (Settings) -> Settings) {
                preferences.value = change(preferences.value)
            }
        },
    )

    private fun run() = runBlocking { check() }

    @Test fun announcesEachReleaseOnce() {
        run()
        run()
        assertEquals(1, shown)
        latest = "v3.0.0"
        run()
        assertEquals(2, shown)
    }

    @Test fun aBlockedNotificationIsRetried() {
        allowed = false
        run()
        allowed = true
        run()
        assertEquals(1, shown)
    }

    @Test fun silentWhenTurnedOff() {
        preferences.value = Settings(updateNotifications = false)
        run()
        assertEquals(0, shown)
    }

    @Test fun nothingToSayWhenUpToDate() {
        installedVersion = "2.0.0"
        run()
        assertEquals(0, shown)
    }
}
