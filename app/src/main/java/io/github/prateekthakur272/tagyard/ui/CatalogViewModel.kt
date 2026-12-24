package io.github.prateekthakur272.tagyard.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.prateekthakur272.tagyard.domain.model.AppListing
import io.github.prateekthakur272.tagyard.domain.model.AppStatus
import io.github.prateekthakur272.tagyard.domain.model.Catalog
import io.github.prateekthakur272.tagyard.domain.model.Developer
import io.github.prateekthakur272.tagyard.domain.model.InstallState
import io.github.prateekthakur272.tagyard.domain.model.Offer
import io.github.prateekthakur272.tagyard.domain.repository.CatalogRepository
import io.github.prateekthakur272.tagyard.domain.repository.InstallRecordRepository
import io.github.prateekthakur272.tagyard.domain.repository.SettingsRepository
import io.github.prateekthakur272.tagyard.domain.service.AppInstaller
import io.github.prateekthakur272.tagyard.domain.service.Device
import io.github.prateekthakur272.tagyard.domain.service.FileExporter
import io.github.prateekthakur272.tagyard.domain.service.PackageService
import io.github.prateekthakur272.tagyard.domain.usecase.GetAppListingsUseCase
import io.github.prateekthakur272.tagyard.domain.usecase.InstallAppUseCase
import io.github.prateekthakur272.tagyard.domain.usecase.SearchAppsUseCase
import io.github.prateekthakur272.tagyard.domain.usecase.SortOrder
import io.github.prateekthakur272.tagyard.service.PlatformService
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatalogUiState(
    val loading: Boolean = true,
    val error: String? = null,
    /** Every app, unfiltered. */
    val all: List<AppListing> = emptyList(),
    /** [all] after category and sort, for the home list. */
    val visible: List<AppListing> = emptyList(),
    /** [all] matching what was typed on the search screen. */
    val results: List<AppListing> = emptyList(),
    val developer: Developer? = null,
    val categories: List<String> = emptyList(),
    val category: String? = null,
    val sort: SortOrder = SortOrder.RECENT,
) {
    val updates: List<AppListing> get() = all.filter { it.status is AppStatus.UpdateAvailable }
}

private data class Load(val catalog: Catalog? = null, val loading: Boolean = true, val error: String? = null)
private data class Filter(val query: String = "", val category: String? = null, val sort: SortOrder = SortOrder.RECENT)

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val catalog: CatalogRepository,
    private val installer: AppInstaller,
    val platform: PlatformService,
    private val getListings: GetAppListingsUseCase,
    private val searchApps: SearchAppsUseCase,
    private val installApp: InstallAppUseCase,
    packages: PackageService,
    installs: InstallRecordRepository,
    device: Device,
    private val settings: SettingsRepository,
    private val exporter: FileExporter,
) : ViewModel() {
    val saveResults = installer.saveResults
    val notificationsEnabled get() = settings.settings.value.updateNotifications

    /** False until a folder is picked, on Android versions without a default one. */
    val canSaveWithoutPicking get() = exporter.hasDefaultFolder || settings.settings.value.saveFolder != null

    fun useSaveFolder(folder: Uri) {
        platform.keepFolderAccess(folder)
        settings.update { it.copy(saveFolder = folder.toString()) }
    }

    fun save(listing: AppListing) = installApp.save(listing)
    val deviceAbis = device.abis
    private val load = MutableStateFlow(Load())
    private val filter = MutableStateFlow(Filter())
    private val resumes = MutableStateFlow(0)

    val installStates = installer.states

    private val listings = combine(
        load,
        merge(packages.changes, installs.changes).onStart { emit(Unit) },
        resumes,
    ) { load, _, _ -> load to getListings(load.catalog?.apps.orEmpty()) }
        .flowOn(Dispatchers.Default)

    val state = combine(listings, filter) { (load, all), filter ->
        CatalogUiState(
            loading = load.loading,
            error = load.error,
            all = all,
            visible = searchApps(all, "", filter.category, filter.sort),
            results = searchApps(all, filter.query, null, filter.sort),
            developer = load.catalog?.developer,
            categories = all.mapNotNull { it.app.category }.distinct().sorted(),
            category = filter.category,
            sort = filter.sort,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CatalogUiState())

    init {
        viewModelScope.launch {
            catalog.cached()?.let { cached -> load.update { it.copy(catalog = cached) } }
            fetch()
        }
    }

    fun refresh() {
        if (load.value.loading) return
        viewModelScope.launch { fetch() }
    }

    private suspend fun fetch() {
        load.update { it.copy(loading = true, error = null) }
        try {
            val fresh = catalog.refresh()
            load.value = Load(fresh, loading = false)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            load.update { it.copy(loading = false, error = e.message ?: "Couldn't load apps") }
        }
    }

    /** Apps may have been installed or removed while we were in the background. */
    fun onResume() = resumes.update { it + 1 }

    fun search(query: String) = filter.update { it.copy(query = query) }
    fun selectCategory(category: String?) = filter.update { it.copy(category = category) }
    fun sortBy(sort: SortOrder) = filter.update { it.copy(sort = sort) }

    fun install(listing: AppListing, offer: Offer? = null) = installApp(listing, offer)
    fun cancel(appId: String) = installer.cancel(appId)

    fun updateAll() = state.value.updates
        .filter { installStates.value[it.app.id].let { s -> s == null || s is InstallState.Failed } }
        .forEach { install(it) }
}
