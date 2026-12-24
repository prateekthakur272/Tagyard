package io.github.prateekthakur272.tagyard.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.prateekthakur272.tagyard.data.local.AnnouncedUpdatesStore
import io.github.prateekthakur272.tagyard.data.local.InstallStore
import io.github.prateekthakur272.tagyard.data.local.SettingsStore
import io.github.prateekthakur272.tagyard.data.repository.OkHttpApkRepository
import io.github.prateekthakur272.tagyard.data.repository.SupabaseCatalogRepository
import io.github.prateekthakur272.tagyard.domain.repository.AnnouncedUpdatesRepository
import io.github.prateekthakur272.tagyard.domain.repository.ApkRepository
import io.github.prateekthakur272.tagyard.domain.repository.CatalogRepository
import io.github.prateekthakur272.tagyard.domain.repository.InstallRecordRepository
import io.github.prateekthakur272.tagyard.domain.repository.SettingsRepository
import io.github.prateekthakur272.tagyard.domain.service.AppInstaller
import io.github.prateekthakur272.tagyard.domain.service.Device
import io.github.prateekthakur272.tagyard.domain.service.FileExporter
import io.github.prateekthakur272.tagyard.domain.service.PackageService
import io.github.prateekthakur272.tagyard.domain.service.UpdateNotifier
import io.github.prateekthakur272.tagyard.service.AndroidDevice
import io.github.prateekthakur272.tagyard.service.AndroidFileExporter
import io.github.prateekthakur272.tagyard.service.AndroidPackageService
import io.github.prateekthakur272.tagyard.service.AndroidPlatformService
import io.github.prateekthakur272.tagyard.service.PlatformService
import io.github.prateekthakur272.tagyard.service.install.AndroidAppInstaller
import io.github.prateekthakur272.tagyard.service.notification.AndroidUpdateNotifier

/** The only place that knows which implementation backs each interface. */
@Module
@InstallIn(SingletonComponent::class)
interface BindingsModule {
    @Binds
    fun catalog(implementation: SupabaseCatalogRepository): CatalogRepository

    @Binds
    fun apks(implementation: OkHttpApkRepository): ApkRepository

    @Binds
    fun installRecords(implementation: InstallStore): InstallRecordRepository

    @Binds
    fun packages(implementation: AndroidPackageService): PackageService

    @Binds
    fun installer(implementation: AndroidAppInstaller): AppInstaller

    @Binds
    fun platform(implementation: AndroidPlatformService): PlatformService

    @Binds
    fun announcedUpdates(implementation: AnnouncedUpdatesStore): AnnouncedUpdatesRepository

    @Binds
    fun notifier(implementation: AndroidUpdateNotifier): UpdateNotifier

    @Binds
    fun settings(implementation: SettingsStore): SettingsRepository

    @Binds
    fun files(implementation: AndroidFileExporter): FileExporter

    @Binds
    fun device(implementation: AndroidDevice): Device
}
